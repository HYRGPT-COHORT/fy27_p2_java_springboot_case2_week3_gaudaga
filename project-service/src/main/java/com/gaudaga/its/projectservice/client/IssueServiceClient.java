package com.gaudaga.its.projectservice.client;

import com.gaudaga.its.projectservice.dto.IssueSummaryDTO;
import com.gaudaga.its.projectservice.dto.IssueStatusUpdateRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Defines the contract for IssueServiceClient.
 */
@FeignClient(name = "issue-service")
public interface IssueServiceClient {

    @GetMapping("/api/issues/project/{projectId}")
    IssueSummaryDTO[] getIssuesByProjectId(@PathVariable("projectId") Long projectId);

    @PutMapping("/api/issues/{issueId}")
    IssueSummaryDTO closeIssue(
            @PathVariable("issueId") Long issueId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Role") String userRole,
            @RequestBody IssueStatusUpdateRequestDTO request
    );
}
