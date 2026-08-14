package com.gaudaga.its.issueservice.dto;

import com.gaudaga.its.issueservice.enums.IssuePriority;
import com.gaudaga.its.issueservice.enums.IssueStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Handles IssueRequestDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueRequestDTO {

    @NotBlank(message = "Summary is required")
    @Size(min = 3, max = 150, message = "Summary must be between 3 and 150 characters")
    private String summary;

    @NotNull(message = "Project ID is required")
    private Long projectId;

    @NotBlank(message = "Description is required")
    @Size(min = 5, message = "Description must be at least 5 characters")
    private String description;

    @NotNull(message = "Priority is required")
    private IssuePriority priority;

    @NotNull(message = "Assignee ID is required")
    private Long assigneeId;

    private IssueStatus status;

    @Size(max = 100, message = "Tag must not exceed 100 characters")
    private String tag;

    @Size(max = 100, message = "Sprint must not exceed 100 characters")
    private String sprint;

    @Min(value = 1, message = "Story point must be at least 1")
    @Max(value = 100, message = "Story point must not exceed 100")
    private Integer storyPoint;
}
