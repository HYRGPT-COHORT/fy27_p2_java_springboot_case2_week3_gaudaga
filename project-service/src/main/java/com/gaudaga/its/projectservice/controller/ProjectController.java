package com.gaudaga.its.projectservice.controller;

import com.gaudaga.its.projectservice.dto.ProjectRequestDTO;
import com.gaudaga.its.projectservice.dto.OwnerProjectsResponseDTO;
import com.gaudaga.its.projectservice.dto.ProjectIssuesResponseDTO;
import com.gaudaga.its.projectservice.dto.ProjectResponseDTO;
import com.gaudaga.its.projectservice.exception.custom.ProjectValidationException;
import com.gaudaga.its.projectservice.exception.custom.UnauthorizedProjectAccessException;
import com.gaudaga.its.projectservice.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
/**
 * Handles ProjectController responsibilities.
 */
@Tag(name = "Project Service", description = "APIs for managing projects")
public class ProjectController {

    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ROLE_HEADER = "X-User-Role";

    private final ProjectService projectService;

    /**
     * Creates controller with injected project service.
     *
     * @param projectService project service implementation
     */
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * Handles GET /api/projects/{projectId}.
     *
     * @param projectId project id path parameter
     * @return project details
     */
    @GetMapping("/{projectId}")
    @Operation(summary = "Retrieve a specific project by ID")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectById(projectId));
    }

    /**
     * Handles PUT /api/projects/{projectId}.
     *
     * @param projectId project id path parameter
     * @param projectRequestDTO updated project payload
     * @param userIdHeader authenticated user id header
     * @param userRoleHeader authenticated user role header
     * @return updated project
     */
    @PutMapping("/{projectId}")
    @Operation(summary = "Update a specific project by project ID")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectRequestDTO projectRequestDTO,
            @Parameter(
                    description = "Authenticated user ID forwarded by API Gateway",
                    example = "1"
            )
            @RequestHeader(USER_ID_HEADER) String userIdHeader,
            @Parameter(
                    description = "Authenticated user role forwarded by API Gateway",
                    example = "PROJECT_OWNER"
            )
            @RequestHeader(USER_ROLE_HEADER) String userRoleHeader
    ) {
        return ResponseEntity.ok(projectService.updateProject(
                projectId,
                projectRequestDTO,
                extractAuthenticatedUserId(userIdHeader),
                extractAuthenticatedRole(userRoleHeader)
        ));
    }

    /**
     * Handles DELETE /api/projects/{projectId}.
     *
     * @param projectId project id path parameter
     * @param userIdHeader authenticated user id header
     * @param userRoleHeader authenticated user role header
     * @return dropped project details
     */
    @DeleteMapping("/{projectId}")
    @Operation(summary = "Drop a specific project by project ID")
    public ResponseEntity<ProjectResponseDTO> dropProject(
            @PathVariable Long projectId,
            @Parameter(
                    description = "Authenticated user ID forwarded by API Gateway",
                    example = "1"
            )
            @RequestHeader(USER_ID_HEADER) String userIdHeader,
            @Parameter(
                    description = "Authenticated user role forwarded by API Gateway",
                    example = "PROJECT_OWNER"
            )
            @RequestHeader(USER_ROLE_HEADER) String userRoleHeader
    ) {
        return ResponseEntity.ok(projectService.dropProject(
                projectId,
                extractAuthenticatedUserId(userIdHeader),
                extractAuthenticatedRole(userRoleHeader)
        ));
    }

    /**
     * Handles GET /api/projects.
     *
     * @return all projects
     */
    @GetMapping
    @Operation(summary = "Retrieve a list of all projects")
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    /**
     * Handles POST /api/projects.
     *
     * @param projectRequestDTO project payload
     * @param userIdHeader authenticated user id header
     * @param userRoleHeader authenticated user role header
     * @return created project
     */
    @PostMapping
    @Operation(summary = "Create a new project")
    public ResponseEntity<ProjectResponseDTO> createProject(
            @Valid @RequestBody ProjectRequestDTO projectRequestDTO,
            @Parameter(
                    description = "Authenticated user ID forwarded by API Gateway",
                    example = "1"
            )
            @RequestHeader(USER_ID_HEADER) String userIdHeader,
            @Parameter(
                    description = "Authenticated user role forwarded by API Gateway",
                    example = "PROJECT_OWNER"
            )
            @RequestHeader(USER_ROLE_HEADER) String userRoleHeader
    ) {
        ProjectResponseDTO createdProject = projectService.createProject(
                projectRequestDTO,
                extractAuthenticatedUserId(userIdHeader),
                extractAuthenticatedRole(userRoleHeader)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
    }

    /**
     * Handles GET /api/projects/{projectId}/issues.
     *
     * @param projectId project id path parameter
     * @return project details with issues
     */
    @GetMapping("/{projectId}/issues")
    @Operation(summary = "Retrieve issues within a specific project by project ID (inter-service)")
    public ResponseEntity<ProjectIssuesResponseDTO> getIssuesByProjectId(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectIssuesById(projectId));
    }

    /**
     * Handles GET /api/projects/projectName/{projectName}/issues.
     *
     * @param projectName project name path parameter
     * @return project details with issues
     */
    @GetMapping("/projectName/{projectName}/issues")
    @Operation(summary = "Retrieve issues within a specific project by project name (inter-service)")
    public ResponseEntity<ProjectIssuesResponseDTO> getIssuesByProjectName(@PathVariable String projectName) {
        return ResponseEntity.ok(projectService.getProjectIssuesByName(projectName));
    }

    /**
     * Handles GET /api/projects/owner/{ownerId}.
     *
     * @param ownerId owner id path parameter
     * @return owner details with owned projects
     */
    @GetMapping("/owner/{ownerId}")
    @Operation(summary = "Retrieve projects owned by a specific user by owner ID")
    public ResponseEntity<OwnerProjectsResponseDTO> getProjectsByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(projectService.getProjectsByOwnerId(ownerId));
    }

    private Long extractAuthenticatedUserId(String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new UnauthorizedProjectAccessException("Missing authenticated user ID");
        }

        try {
            return Long.valueOf(userIdHeader);
        } catch (NumberFormatException ex) {
            throw new ProjectValidationException("Invalid authenticated user ID header");
        }
    }

    private String extractAuthenticatedRole(String userRoleHeader) {
        if (userRoleHeader == null || userRoleHeader.isBlank()) {
            throw new UnauthorizedProjectAccessException("Missing authenticated user role");
        }
        return userRoleHeader;
    }
}
