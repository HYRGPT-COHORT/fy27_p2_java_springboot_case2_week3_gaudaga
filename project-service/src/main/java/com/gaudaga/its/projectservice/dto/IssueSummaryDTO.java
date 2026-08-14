package com.gaudaga.its.projectservice.dto;

import com.gaudaga.its.projectservice.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Handles IssueSummaryDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueSummaryDTO {

    private Long id;

    private String summary;

    private Long projectId;

    private Long projectOwnerId;

    private String description;

    private String priority;

    private Long assigneeId;

    private String status;

    private LocalDateTime createdOn;

    private LocalDateTime lastUpdatedOn;

    private String tag;

    private String sprint;

    private Integer storyPoint;
}
