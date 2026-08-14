package com.gaudaga.its.projectservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Handles IssueStatusUpdateRequestDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueStatusUpdateRequestDTO {

    private String status;
}
