package com.gaudaga.its.projectservice.service;

import com.gaudaga.its.projectservice.dto.ProjectRequestDTO;
import com.gaudaga.its.projectservice.dto.OwnerProjectsResponseDTO;
import com.gaudaga.its.projectservice.dto.ProjectIssuesResponseDTO;
import com.gaudaga.its.projectservice.dto.ProjectResponseDTO;

import java.util.List;

/**
 * Defines the contract for ProjectService.
 */
public interface ProjectService {

    /**
     * Creates a project owned by authenticated user.
     *
     * @param projectRequestDTO project payload
     * @param authenticatedUserId owner user id from gateway
     * @param authenticatedRole user role from gateway
     * @return created project
     */
    ProjectResponseDTO createProject(ProjectRequestDTO projectRequestDTO, Long authenticatedUserId, String authenticatedRole);

    /**
     * Retrieves all projects.
     *
     * @return list of projects
     */
    List<ProjectResponseDTO> getAllProjects();

    /**
     * Retrieves one project by id.
     *
     * @param projectId project id
     * @return project details
     */
    ProjectResponseDTO getProjectById(Long projectId);

    /**
     * Updates project details with authorization checks.
     *
     * @param projectId project id
     * @param projectRequestDTO updated project payload
     * @param authenticatedUserId authenticated user id
     * @param authenticatedRole authenticated role
     * @return updated project
     */
    ProjectResponseDTO updateProject(Long projectId, ProjectRequestDTO projectRequestDTO, Long authenticatedUserId, String authenticatedRole);

    /**
     * Soft-drops a project and triggers issue closure.
     *
     * @param projectId project id
     * @param authenticatedUserId authenticated user id
     * @param authenticatedRole authenticated role
     * @return dropped project
     */
    ProjectResponseDTO dropProject(Long projectId, Long authenticatedUserId, String authenticatedRole);

    /**
     * Retrieves owner details and all projects for that owner.
     *
     * @param ownerId owner id
     * @return owner+projects composite response
     */
    OwnerProjectsResponseDTO getProjectsByOwnerId(Long ownerId);

    /**
     * Retrieves project details and issues by project id.
     *
     * @param projectId project id
     * @return project+issues composite response
     */
    ProjectIssuesResponseDTO getProjectIssuesById(Long projectId);

    /**
     * Retrieves project details and issues by project name.
     *
     * @param projectName project name
     * @return project+issues composite response
     */
    ProjectIssuesResponseDTO getProjectIssuesByName(String projectName);

    /**
     * Retrieves a project by name.
     *
     * @param projectName project name
     * @return project details
     */
    ProjectResponseDTO getProjectByName(String projectName);
}
