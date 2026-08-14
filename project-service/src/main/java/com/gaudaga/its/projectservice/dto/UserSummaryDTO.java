package com.gaudaga.its.projectservice.dto;

import com.gaudaga.its.projectservice.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Handles UserSummaryDTO responsibilities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSummaryDTO {

    private Long id;

    private String name;

    private String email;

    private String profileImage;

    private UserRole role;
}
