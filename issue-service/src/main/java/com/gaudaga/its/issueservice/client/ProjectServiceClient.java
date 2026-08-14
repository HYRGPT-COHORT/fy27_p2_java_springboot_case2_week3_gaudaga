package com.gaudaga.its.issueservice.client;

import com.gaudaga.its.issueservice.client.dto.ProjectClientResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Defines the contract for ProjectServiceClient.
 */
@FeignClient(name = "project-service")
public interface ProjectServiceClient {

    @GetMapping("/api/projects/{projectId}")
    ProjectClientResponseDTO getProjectById(@PathVariable("projectId") Long projectId);
}
