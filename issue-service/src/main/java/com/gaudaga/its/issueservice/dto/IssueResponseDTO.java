package com.gaudaga.its.issueservice.dto;

import com.gaudaga.its.issueservice.enums.IssuePriority;
import com.gaudaga.its.issueservice.enums.IssueStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Handles IssueResponseDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueResponseDTO {

    private Long id;

    private String summary;

    private Long projectId;

    private Long projectOwnerId;

    private String description;

    private IssuePriority priority;

    private Long assigneeId;

    private IssueStatus status;

    private LocalDateTime createdOn;

    private LocalDateTime lastUpdatedOn;

    private String tag;

    private String sprint;

    private Integer storyPoint;
}
