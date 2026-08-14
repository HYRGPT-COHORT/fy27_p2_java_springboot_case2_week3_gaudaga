package com.gaudaga.its.projectservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Handles ProjectIssuesResponseDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectIssuesResponseDTO {

    private ProjectResponseDTO project;

    private List<IssueSummaryDTO> issues;
}
