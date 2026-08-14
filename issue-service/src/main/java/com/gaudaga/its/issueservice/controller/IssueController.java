package com.gaudaga.its.issueservice.controller;

import com.gaudaga.its.issueservice.dto.IssueRequestDTO;
import com.gaudaga.its.issueservice.dto.IssueResponseDTO;
import com.gaudaga.its.issueservice.dto.IssueUpdateRequestDTO;
import com.gaudaga.its.issueservice.exception.custom.IssueValidationException;
import com.gaudaga.its.issueservice.exception.custom.UnauthorizedIssueAccessException;
import com.gaudaga.its.issueservice.service.IssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
/**
 * Handles IssueController responsibilities.
 */
@Tag(name = "Issue Service", description = "APIs for managing issues")
public class IssueController {

    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ROLE_HEADER = "X-User-Role";

    private final IssueService issueService;

    /**
     * Creates controller with injected issue service.
     *
     * @param issueService issue service implementation
     */
    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    /**
     * Handles GET /api/issues/{id}.
     *
     * @param id issue id path parameter
     * @return issue details
     */
    @GetMapping("/{id}")
    @Operation(summary = "Retrieve details of a specific issue by issue ID")
    public ResponseEntity<IssueResponseDTO> getIssueById(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.getIssueById(id));
    }

    /**
     * Handles PUT /api/issues/{id}.
     *
     * @param id issue id path parameter
     * @param issueUpdateRequestDTO issue update payload
     * @param userIdHeader authenticated user id header
     * @param userRoleHeader authenticated role header
     * @return updated issue
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update details of a specific issue by issue ID")
    public ResponseEntity<IssueResponseDTO> updateIssue(
            @PathVariable Long id,
            @Valid @RequestBody IssueUpdateRequestDTO issueUpdateRequestDTO,
            @Parameter(description = "Authenticated user ID forwarded by API Gateway", example = "1")
            @RequestHeader(USER_ID_HEADER) String userIdHeader,
            @Parameter(description = "Authenticated user role forwarded by API Gateway", example = "PROJECT_OWNER")
            @RequestHeader(USER_ROLE_HEADER) String userRoleHeader
    ) {
        return ResponseEntity.ok(issueService.updateIssue(
                id,
                issueUpdateRequestDTO,
                extractAuthenticatedUserId(userIdHeader),
                extractAuthenticatedRole(userRoleHeader)
        ));
    }

    /**
     * Handles GET /api/issues.
     *
     * @return all issues
     */
    @GetMapping
    @Operation(summary = "Retrieve a list of all issues")
    public ResponseEntity<List<IssueResponseDTO>> getAllIssues() {
        return ResponseEntity.ok(issueService.getAllIssues());
    }

    /**
     * Handles POST /api/issues.
     *
     * @param issueRequestDTO issue creation payload
     * @param userIdHeader authenticated user id header
     * @param userRoleHeader authenticated role header
     * @return created issue
     */
    @PostMapping
    @Operation(summary = "Create a new issue")
    public ResponseEntity<IssueResponseDTO> createIssue(
            @Valid @RequestBody IssueRequestDTO issueRequestDTO,
            @Parameter(description = "Authenticated user ID forwarded by API Gateway", example = "1")
            @RequestHeader(USER_ID_HEADER) String userIdHeader,
            @Parameter(description = "Authenticated user role forwarded by API Gateway", example = "PROJECT_OWNER")
            @RequestHeader(USER_ROLE_HEADER) String userRoleHeader
    ) {
        IssueResponseDTO createdIssue = issueService.createIssue(
                issueRequestDTO,
                extractAuthenticatedUserId(userIdHeader),
                extractAuthenticatedRole(userRoleHeader)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(createdIssue);
    }

    /**
     * Handles GET /api/issues/project/{projectId}.
     *
     * @param projectId project id path parameter
     * @return list of project issues
     */
    @GetMapping("/project/{projectId}")
    @Operation(summary = "Retrieve issues within a specific project by project ID")
    public ResponseEntity<List<IssueResponseDTO>> getIssuesByProjectId(@PathVariable Long projectId) {
        return ResponseEntity.ok(issueService.getIssuesByProjectId(projectId));
    }

    /**
     * Handles GET /api/issues/owner/{ownerId}.
     *
     * @param ownerId project owner id path parameter
     * @return list of owner-scoped issues
     */
    @GetMapping("/owner/{ownerId}")
    @Operation(summary = "Retrieve issues owned by a specific user by owner ID")
    public ResponseEntity<List<IssueResponseDTO>> getIssuesByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(issueService.getIssuesByOwnerId(ownerId));
    }

    /**
     * Handles GET /api/issues/assignee/{assigneeId}.
     *
     * @param assigneeId assignee user id path parameter
     * @return list of assigned issues
     */
    @GetMapping("/assignee/{assigneeId}")
    @Operation(summary = "Retrieve issues assigned to a specific user by assignee ID")
    public ResponseEntity<List<IssueResponseDTO>> getIssuesByAssigneeId(@PathVariable Long assigneeId) {
        return ResponseEntity.ok(issueService.getIssuesByAssigneeId(assigneeId));
    }

    private Long extractAuthenticatedUserId(String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new UnauthorizedIssueAccessException("Missing authenticated user ID");
        }

        try {
            return Long.valueOf(userIdHeader);
        } catch (NumberFormatException ex) {
            throw new IssueValidationException("Invalid authenticated user ID header");
        }
    }

    private String extractAuthenticatedRole(String userRoleHeader) {
        if (userRoleHeader == null || userRoleHeader.isBlank()) {
            throw new UnauthorizedIssueAccessException("Missing authenticated user role");
        }
        return userRoleHeader;
    }
}
