package com.gaudaga.its.projectservice.serviceImpl;

import com.gaudaga.its.projectservice.dto.ProjectRequestDTO;
import com.gaudaga.its.projectservice.dto.OwnerProjectsResponseDTO;
import com.gaudaga.its.projectservice.dto.ProjectIssuesResponseDTO;
import com.gaudaga.its.projectservice.dto.IssueSummaryDTO;
import com.gaudaga.its.projectservice.dto.IssueStatusUpdateRequestDTO;
import com.gaudaga.its.projectservice.dto.ProjectResponseDTO;
import com.gaudaga.its.projectservice.dto.UserSummaryDTO;
import com.gaudaga.its.projectservice.client.IssueServiceClient;
import com.gaudaga.its.projectservice.entity.Project;
import com.gaudaga.its.projectservice.enums.ProjectStatus;
import com.gaudaga.its.projectservice.exception.custom.ProjectAlreadyExistsException;
import com.gaudaga.its.projectservice.exception.custom.ProjectDroppedException;
import com.gaudaga.its.projectservice.exception.custom.ProjectNotFoundException;
import com.gaudaga.its.projectservice.exception.custom.ProjectValidationException;
import com.gaudaga.its.projectservice.exception.custom.UnauthorizedProjectAccessException;
import com.gaudaga.its.projectservice.repository.ProjectRepo;
import com.gaudaga.its.projectservice.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * Handles ProjectServiceImpl responsibilities.
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private static final String PROJECT_OWNER_ROLE = "PROJECT_OWNER";
    private static final String USER_SERVICE_BASE_URL = "http://user-service";

    private final ProjectRepo projectRepo;
    private final RestTemplate restTemplate;
    private final IssueServiceClient issueServiceClient;

    /**
     * Creates service with repository, REST client, and Feign client dependencies.
     */
    public ProjectServiceImpl(ProjectRepo projectRepo, RestTemplate restTemplate, IssueServiceClient issueServiceClient) {
        this.projectRepo = projectRepo;
        this.restTemplate = restTemplate;
        this.issueServiceClient = issueServiceClient;
    }

    /**
     * Creates a project for the authenticated project owner.
     */
    @Override
    public ProjectResponseDTO createProject(ProjectRequestDTO projectRequestDTO, Long authenticatedUserId, String authenticatedRole) {
        validateProjectOwnerRole(authenticatedRole);
        validateProjectDates(projectRequestDTO);
        ProjectStatus projectStatus = resolveCreateStatus(projectRequestDTO.getStatus());

        if (projectRepo.existsByProjectName(projectRequestDTO.getProjectName())) {
            throw new ProjectAlreadyExistsException("Project with name " + projectRequestDTO.getProjectName() + " already exists");
        }

        Project project = Project.builder()
                .projectName(projectRequestDTO.getProjectName())
                .startDate(projectRequestDTO.getStartDate())
                .endDate(projectRequestDTO.getEndDate())
                .projectOwnerId(authenticatedUserId)
                .status(projectStatus)
                .build();

        return toResponseDTO(projectRepo.save(project));
    }

    /**
     * Retrieves all projects.
     */
    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepo.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    /**
     * Retrieves project details by id.
     */
    @Override
    public ProjectResponseDTO getProjectById(Long projectId) {
        return toResponseDTO(getExistingProject(projectId));
    }

    /**
     * Updates an existing project after role, ownership, and lifecycle validation.
     */
    @Override
    public ProjectResponseDTO updateProject(Long projectId, ProjectRequestDTO projectRequestDTO, Long authenticatedUserId, String authenticatedRole) {
        validateProjectOwnerRole(authenticatedRole);
        validateProjectDates(projectRequestDTO);

        Project existingProject = getExistingProject(projectId);
        validateOwnerAccess(existingProject, authenticatedUserId);
        validateProjectCanBeUpdated(existingProject);
        validateUpdateStatus(existingProject.getStatus(), projectRequestDTO.getStatus());

        if (!existingProject.getProjectName().equals(projectRequestDTO.getProjectName())
                && projectRepo.existsByProjectName(projectRequestDTO.getProjectName())) {
            throw new ProjectAlreadyExistsException("Project with name " + projectRequestDTO.getProjectName() + " already exists");
        }

        existingProject.setProjectName(projectRequestDTO.getProjectName());
        existingProject.setStartDate(projectRequestDTO.getStartDate());
        existingProject.setEndDate(projectRequestDTO.getEndDate());
        existingProject.setStatus(projectRequestDTO.getStatus());

        return toResponseDTO(projectRepo.save(existingProject));
    }

    /**
     * Drops a project and closes all issues under that project.
     */
    @Override
    public ProjectResponseDTO dropProject(Long projectId, Long authenticatedUserId, String authenticatedRole) {
        validateProjectOwnerRole(authenticatedRole);

        Project existingProject = getExistingProject(projectId);
        validateOwnerAccess(existingProject, authenticatedUserId);

        if (existingProject.getStatus() == ProjectStatus.DROPPED) {
            throw new ProjectDroppedException("Project is already dropped");
        }

        existingProject.setStatus(ProjectStatus.DROPPED);
        Project droppedProject = projectRepo.save(existingProject);

        closeIssuesForDroppedProject(projectId, authenticatedUserId, authenticatedRole);
        return toResponseDTO(droppedProject);
    }

    /**
     * Retrieves owner details and all projects owned by that user.
     */
    @Override
    public OwnerProjectsResponseDTO getProjectsByOwnerId(Long ownerId) {
        UserSummaryDTO owner = fetchOwnerDetails(ownerId);

        List<ProjectResponseDTO> projects = projectRepo.findByProjectOwnerId(ownerId)
                .stream()
                .map(this::toResponseDTO)
                .toList();

        return OwnerProjectsResponseDTO.builder()
                .user(owner)
                .projects(projects)
                .build();
    }

    /**
     * Retrieves project details and issues using project id.
     */
    @Override
    public ProjectIssuesResponseDTO getProjectIssuesById(Long projectId) {
        Project project = getExistingProject(projectId);
        IssueSummaryDTO[] issueArray = issueServiceClient.getIssuesByProjectId(projectId);

        List<IssueSummaryDTO> issues = issueArray == null ? List.of() : List.of(issueArray);

        return ProjectIssuesResponseDTO.builder()
                .project(toResponseDTO(project))
                .issues(issues)
                .build();
    }

    /**
     * Retrieves project details and issues using project name.
     */
    @Override
    public ProjectIssuesResponseDTO getProjectIssuesByName(String projectName) {
        Project project = getExistingProjectByName(projectName);
        return getProjectIssuesById(project.getId());
    }

    /**
     * Retrieves a project by name.
     */
    @Override
    public ProjectResponseDTO getProjectByName(String projectName) {
        return toResponseDTO(getExistingProjectByName(projectName));
    }

    private Project getExistingProject(Long projectId) {
        return projectRepo.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));
    }

    private Project getExistingProjectByName(String projectName) {
        return projectRepo.findByProjectName(projectName)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with name: " + projectName));
    }

    private void validateProjectOwnerRole(String authenticatedRole) {
        if (!PROJECT_OWNER_ROLE.equals(authenticatedRole)) {
            throw new UnauthorizedProjectAccessException("Only PROJECT_OWNER can perform this operation");
        }
    }

    private void validateOwnerAccess(Project project, Long authenticatedUserId) {
        if (!project.getProjectOwnerId().equals(authenticatedUserId)) {
            throw new UnauthorizedProjectAccessException("You can only manage your own projects");
        }
    }

    private void validateProjectCanBeUpdated(Project project) {
        if (project.getStatus() == ProjectStatus.DROPPED) {
            throw new ProjectDroppedException("Dropped projects cannot be updated");
        }

        if (project.getStatus() == ProjectStatus.COMPLETED) {
            throw new ProjectValidationException("Completed projects cannot be updated");
        }
    }

    private void validateProjectDates(ProjectRequestDTO projectRequestDTO) {
        if (projectRequestDTO.getEndDate().isBefore(projectRequestDTO.getStartDate())) {
            throw new ProjectValidationException("End date cannot be earlier than start date");
        }
    }

    private ProjectStatus resolveCreateStatus(ProjectStatus requestedStatus) {
        if (requestedStatus == null) {
            return ProjectStatus.PLANNED;
        }

        if (requestedStatus != ProjectStatus.PLANNED) {
            throw new ProjectValidationException("New projects must be created with PLANNED status only");
        }

        return requestedStatus;
    }

    private void validateUpdateStatus(ProjectStatus currentStatus, ProjectStatus requestedStatus) {
        if (requestedStatus == null) {
            throw new ProjectValidationException("Status is required for project updates");
        }

        if (requestedStatus == ProjectStatus.DROPPED) {
            throw new ProjectValidationException("Use delete/drop operation to drop a project");
        }

        if (currentStatus == ProjectStatus.PLANNED
                && requestedStatus != ProjectStatus.PLANNED
                && requestedStatus != ProjectStatus.ONGOING) {
            throw new ProjectValidationException("PLANNED projects can only move to PLANNED or ONGOING");
        }

        if (currentStatus == ProjectStatus.ONGOING
                && requestedStatus != ProjectStatus.ONGOING
                && requestedStatus != ProjectStatus.COMPLETED) {
            throw new ProjectValidationException("ONGOING projects can only move to ONGOING or COMPLETED");
        }
    }

    private ProjectResponseDTO toResponseDTO(Project project) {
        return ProjectResponseDTO.builder()
                .id(project.getId())
                .projectName(project.getProjectName())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .projectOwnerId(project.getProjectOwnerId())
                .status(project.getStatus())
                .build();
    }

    private UserSummaryDTO fetchOwnerDetails(Long ownerId) {
        String url = USER_SERVICE_BASE_URL + "/api/users/" + ownerId;
        UserSummaryDTO user = restTemplate.getForObject(url, UserSummaryDTO.class);
        if (user == null) {
            throw new ProjectValidationException("Owner details could not be loaded for user id: " + ownerId);
        }
        return user;
    }

    private void closeIssuesForDroppedProject(Long projectId, Long authenticatedUserId, String authenticatedRole) {
        IssueSummaryDTO[] issuesArray = issueServiceClient.getIssuesByProjectId(projectId);
        if (issuesArray == null || issuesArray.length == 0) {
            return;
        }

        IssueStatusUpdateRequestDTO closeRequest = IssueStatusUpdateRequestDTO.builder()
                .status("CLOSED")
                .build();

        for (IssueSummaryDTO issue : issuesArray) {
            issueServiceClient.closeIssue(issue.getId(), authenticatedUserId, authenticatedRole, closeRequest);
        }
    }
}
