package com.gaudaga.its.issueservice.serviceImpl;

import com.gaudaga.its.issueservice.client.ProjectServiceClient;
import com.gaudaga.its.issueservice.client.UserServiceClient;
import com.gaudaga.its.issueservice.client.dto.ProjectClientResponseDTO;
import com.gaudaga.its.issueservice.dto.IssueRequestDTO;
import com.gaudaga.its.issueservice.dto.IssueResponseDTO;
import com.gaudaga.its.issueservice.dto.IssueUpdateRequestDTO;
import com.gaudaga.its.issueservice.entity.Issue;
import com.gaudaga.its.issueservice.enums.IssueStatus;
import com.gaudaga.its.issueservice.exception.custom.IssueNotFoundException;
import com.gaudaga.its.issueservice.exception.custom.IssueValidationException;
import com.gaudaga.its.issueservice.exception.custom.UnauthorizedIssueAccessException;
import com.gaudaga.its.issueservice.repository.IssueRepo;
import com.gaudaga.its.issueservice.service.IssueService;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Handles IssueServiceImpl responsibilities.
 */
@Service
public class IssueServiceImpl implements IssueService {

    private static final String PROJECT_OWNER_ROLE = "PROJECT_OWNER";
    private static final String ASSIGNEE_ROLE = "ASSIGNEE";

    private final IssueRepo issueRepo;
    private final ProjectServiceClient projectServiceClient;
    private final UserServiceClient userServiceClient;

    /**
     * Creates service with repository and external service clients.
     */
    public IssueServiceImpl(
            IssueRepo issueRepo,
            ProjectServiceClient projectServiceClient,
            UserServiceClient userServiceClient
    ) {
        this.issueRepo = issueRepo;
        this.projectServiceClient = projectServiceClient;
        this.userServiceClient = userServiceClient;
    }

    /**
     * Creates an issue under a valid project owned by the authenticated project owner.
     */
    @Override
    public IssueResponseDTO createIssue(IssueRequestDTO issueRequestDTO, Long authenticatedUserId, String authenticatedRole) {
        validateProjectOwnerRole(authenticatedRole);
        ProjectClientResponseDTO project = getAccessibleProject(issueRequestDTO.getProjectId());
        validateProjectOwnership(project, authenticatedUserId);
        validateProjectAllowsIssueCreation(project);
        validateAssigneeExists(issueRequestDTO.getAssigneeId());

        IssueStatus issueStatus = resolveCreateStatus(issueRequestDTO.getStatus());

        Issue issue = Issue.builder()
                .summary(issueRequestDTO.getSummary())
                .projectId(issueRequestDTO.getProjectId())
                .projectOwnerId(project.getProjectOwnerId())
                .description(issueRequestDTO.getDescription())
                .priority(issueRequestDTO.getPriority())
                .assigneeId(issueRequestDTO.getAssigneeId())
                .status(issueStatus)
                .tag(issueRequestDTO.getTag())
                .sprint(issueRequestDTO.getSprint())
                .storyPoint(issueRequestDTO.getStoryPoint())
                .build();

        return toResponseDTO(issueRepo.save(issue));
    }

    /**
     * Retrieves issue details by id.
     */
    @Override
    public IssueResponseDTO getIssueById(Long issueId) {
        return toResponseDTO(getExistingIssue(issueId));
    }

    /**
     * Retrieves all issues.
     */
    @Override
    public List<IssueResponseDTO> getAllIssues() {
        return issueRepo.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    /**
     * Updates an issue using role-specific authorization and update rules.
     */
    @Override
    public IssueResponseDTO updateIssue(Long issueId, IssueUpdateRequestDTO issueUpdateRequestDTO, Long authenticatedUserId, String authenticatedRole) {
        Issue issue = getExistingIssue(issueId);
        validateIssueIsNotClosed(issue);

        if (PROJECT_OWNER_ROLE.equals(authenticatedRole)) {
            validateOwnerAccess(issue, authenticatedUserId);
            applyOwnerUpdate(issue, issueUpdateRequestDTO);
        } else if (ASSIGNEE_ROLE.equals(authenticatedRole)) {
            validateAssigneeAccess(issue, authenticatedUserId);
            applyAssigneeUpdate(issue, issueUpdateRequestDTO);
        } else {
            throw new UnauthorizedIssueAccessException("Unsupported role for issue update");
        }

        return toResponseDTO(issueRepo.save(issue));
    }

    /**
     * Retrieves all issues in a specific project.
     */
    @Override
    public List<IssueResponseDTO> getIssuesByProjectId(Long projectId) {
        return issueRepo.findByProjectId(projectId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    /**
     * Retrieves all issues associated with projects owned by a user.
     */
    @Override
    public List<IssueResponseDTO> getIssuesByOwnerId(Long ownerId) {
        return issueRepo.findByProjectOwnerId(ownerId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    /**
     * Retrieves all issues assigned to a user.
     */
    @Override
    public List<IssueResponseDTO> getIssuesByAssigneeId(Long assigneeId) {
        return issueRepo.findByAssigneeId(assigneeId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private Issue getExistingIssue(Long issueId) {
        return issueRepo.findById(issueId)
                .orElseThrow(() -> new IssueNotFoundException("Issue not found with id: " + issueId));
    }

    private void validateProjectOwnerRole(String authenticatedRole) {
        if (!PROJECT_OWNER_ROLE.equals(authenticatedRole)) {
            throw new UnauthorizedIssueAccessException("Only PROJECT_OWNER can create issues");
        }
    }

    private ProjectClientResponseDTO getAccessibleProject(Long projectId) {
        try {
            return projectServiceClient.getProjectById(projectId);
        } catch (FeignException.NotFound ex) {
            throw new IssueValidationException("Project not found with id: " + projectId);
        }
    }

    private void validateProjectOwnership(ProjectClientResponseDTO project, Long authenticatedUserId) {
        if (!authenticatedUserId.equals(project.getProjectOwnerId())) {
            throw new UnauthorizedIssueAccessException("You can only create issues in your own projects");
        }
    }

    private void validateProjectAllowsIssueCreation(ProjectClientResponseDTO project) {
        if ("DROPPED".equals(project.getStatus())) {
            throw new IssueValidationException("Cannot create issues for a dropped project");
        }

        if ("COMPLETED".equals(project.getStatus())) {
            throw new IssueValidationException("Cannot create issues for a completed project");
        }
    }

    private void validateAssigneeExists(Long assigneeId) {
        try {
            userServiceClient.getUserById(assigneeId);
        } catch (FeignException.NotFound ex) {
            throw new IssueValidationException("Assignee not found with id: " + assigneeId);
        }
    }

    private IssueStatus resolveCreateStatus(IssueStatus requestedStatus) {
        if (requestedStatus == null) {
            return IssueStatus.TODO;
        }

        if (requestedStatus != IssueStatus.TODO) {
            throw new IssueValidationException("New issues must be created with TODO status only");
        }

        return requestedStatus;
    }

    private void validateIssueIsNotClosed(Issue issue) {
        if (issue.getStatus() == IssueStatus.CLOSED) {
            throw new IssueValidationException("Closed issues cannot be updated");
        }
    }

    private void validateOwnerAccess(Issue issue, Long authenticatedUserId) {
        if (!issue.getProjectOwnerId().equals(authenticatedUserId)) {
            throw new UnauthorizedIssueAccessException("You can only manage issues from your own projects");
        }
    }

    private void validateAssigneeAccess(Issue issue, Long authenticatedUserId) {
        if (!issue.getAssigneeId().equals(authenticatedUserId)) {
            throw new UnauthorizedIssueAccessException("You can only update issues assigned to you");
        }
    }

    private void applyOwnerUpdate(Issue issue, IssueUpdateRequestDTO issueUpdateRequestDTO) {
        if (issueUpdateRequestDTO.getSummary() != null) {
            issue.setSummary(issueUpdateRequestDTO.getSummary());
        }
        if (issueUpdateRequestDTO.getDescription() != null) {
            issue.setDescription(issueUpdateRequestDTO.getDescription());
        }
        if (issueUpdateRequestDTO.getPriority() != null) {
            issue.setPriority(issueUpdateRequestDTO.getPriority());
        }
        if (issueUpdateRequestDTO.getAssigneeId() != null) {
            validateAssigneeExists(issueUpdateRequestDTO.getAssigneeId());
            issue.setAssigneeId(issueUpdateRequestDTO.getAssigneeId());
        }
        if (issueUpdateRequestDTO.getStatus() != null) {
            issue.setStatus(issueUpdateRequestDTO.getStatus());
        }
        if (issueUpdateRequestDTO.getTag() != null) {
            issue.setTag(issueUpdateRequestDTO.getTag());
        }
        if (issueUpdateRequestDTO.getSprint() != null) {
            issue.setSprint(issueUpdateRequestDTO.getSprint());
        }
        if (issueUpdateRequestDTO.getStoryPoint() != null) {
            issue.setStoryPoint(issueUpdateRequestDTO.getStoryPoint());
        }
    }

    private void applyAssigneeUpdate(Issue issue, IssueUpdateRequestDTO issueUpdateRequestDTO) {
        if (issueUpdateRequestDTO.getStatus() == null) {
            throw new IssueValidationException("Assignee update must include status");
        }

        if (hasNonStatusUpdate(issueUpdateRequestDTO)) {
            throw new UnauthorizedIssueAccessException("Assignee can update only the issue status");
        }

        if (issueUpdateRequestDTO.getStatus() == IssueStatus.CLOSED) {
            throw new UnauthorizedIssueAccessException("Only PROJECT_OWNER can move an issue to CLOSED");
        }

        issue.setStatus(issueUpdateRequestDTO.getStatus());
    }

    private boolean hasNonStatusUpdate(IssueUpdateRequestDTO issueUpdateRequestDTO) {
        return issueUpdateRequestDTO.getSummary() != null
                || issueUpdateRequestDTO.getDescription() != null
                || issueUpdateRequestDTO.getPriority() != null
                || issueUpdateRequestDTO.getAssigneeId() != null
                || issueUpdateRequestDTO.getTag() != null
                || issueUpdateRequestDTO.getSprint() != null
                || issueUpdateRequestDTO.getStoryPoint() != null;
    }

    private IssueResponseDTO toResponseDTO(Issue issue) {
        return IssueResponseDTO.builder()
                .id(issue.getId())
                .summary(issue.getSummary())
                .projectId(issue.getProjectId())
                .projectOwnerId(issue.getProjectOwnerId())
                .description(issue.getDescription())
                .priority(issue.getPriority())
                .assigneeId(issue.getAssigneeId())
                .status(issue.getStatus())
                .createdOn(issue.getCreatedOn())
                .lastUpdatedOn(issue.getLastUpdatedOn())
                .tag(issue.getTag())
                .sprint(issue.getSprint())
                .storyPoint(issue.getStoryPoint())
                .build();
    }
}
