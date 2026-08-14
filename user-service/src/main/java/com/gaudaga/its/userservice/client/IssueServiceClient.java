package com.gaudaga.its.userservice.client;

import com.gaudaga.its.userservice.dto.IssueSummaryDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Defines the contract for IssueServiceClient.
 */
@FeignClient(name = "issue-service")
public interface IssueServiceClient {

    @GetMapping("/api/issues/assignee/{assigneeId}")
    IssueSummaryDTO[] getIssuesByAssigneeId(@PathVariable("assigneeId") Long assigneeId);
}
