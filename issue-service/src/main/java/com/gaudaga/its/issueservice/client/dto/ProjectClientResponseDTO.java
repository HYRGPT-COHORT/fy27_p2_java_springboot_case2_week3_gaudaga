package com.gaudaga.its.issueservice.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Handles ProjectClientResponseDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectClientResponseDTO {

    private Long id;

    private Long projectOwnerId;

    private String status;
}
