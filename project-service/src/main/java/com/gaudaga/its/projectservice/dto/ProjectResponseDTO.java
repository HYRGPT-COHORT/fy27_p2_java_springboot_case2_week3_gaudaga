package com.gaudaga.its.projectservice.dto;

import com.gaudaga.its.projectservice.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Handles ProjectResponseDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponseDTO {

    private Long id;

    private String projectName;

    private LocalDate startDate;

    private LocalDate endDate;

    private Long projectOwnerId;

    private ProjectStatus status;
}
