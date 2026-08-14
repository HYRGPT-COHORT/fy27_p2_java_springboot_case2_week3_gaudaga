package com.gaudaga.its.issueservice.service;

import com.gaudaga.its.issueservice.dto.IssueRequestDTO;
import com.gaudaga.its.issueservice.dto.IssueResponseDTO;
import com.gaudaga.its.issueservice.dto.IssueUpdateRequestDTO;

import java.util.List;

/**
 * Defines the contract for IssueService.
 */
public interface IssueService {

    /**
     * Creates a new issue.
     *
     * @param issueRequestDTO issue creation payload
     * @param authenticatedUserId authenticated user id
     * @param authenticatedRole authenticated user role
     * @return created issue details
     */
    IssueResponseDTO createIssue(IssueRequestDTO issueRequestDTO, Long authenticatedUserId, String authenticatedRole);

    /**
     * Retrieves issue details by id.
     *
     * @param issueId issue id
     * @return issue details
     */
    IssueResponseDTO getIssueById(Long issueId);

    /**
     * Retrieves all issues.
     *
     * @return list of issues
     */
    List<IssueResponseDTO> getAllIssues();

    /**
     * Updates an issue based on authenticated role rules.
     *
     * @param issueId issue id
     * @param issueUpdateRequestDTO issue update payload
     * @param authenticatedUserId authenticated user id
     * @param authenticatedRole authenticated role
     * @return updated issue details
     */
    IssueResponseDTO updateIssue(Long issueId, IssueUpdateRequestDTO issueUpdateRequestDTO, Long authenticatedUserId, String authenticatedRole);

    /**
     * Retrieves all issues for a specific project.
     *
     * @param projectId project id
     * @return list of issues in the project
     */
    List<IssueResponseDTO> getIssuesByProjectId(Long projectId);

    /**
     * Retrieves all issues owned by a specific project owner.
     *
     * @param ownerId project owner id
     * @return list of owner-scoped issues
     */
    List<IssueResponseDTO> getIssuesByOwnerId(Long ownerId);

    /**
     * Retrieves all issues assigned to a specific assignee.
     *
     * @param assigneeId assignee user id
     * @return list of assigned issues
     */
    List<IssueResponseDTO> getIssuesByAssigneeId(Long assigneeId);
}
