package com.gaudaga.its.projectservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Handles OwnerProjectsResponseDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerProjectsResponseDTO {

    private UserSummaryDTO user;

    private List<ProjectResponseDTO> projects;
}
