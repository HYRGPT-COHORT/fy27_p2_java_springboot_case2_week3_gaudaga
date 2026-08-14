package com.gaudaga.its.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Handles UserIssuesResponseDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserIssuesResponseDTO {

    private UserResponseDTO user;

    private List<IssueSummaryDTO> issues;
}
