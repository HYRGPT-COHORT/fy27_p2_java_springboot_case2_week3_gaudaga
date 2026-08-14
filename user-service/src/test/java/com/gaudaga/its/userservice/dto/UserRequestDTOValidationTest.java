package com.gaudaga.its.userservice.dto;

import com.gaudaga.its.userservice.enums.Role;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRequestDTOValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldRejectNameContainingNumbers() {
        UserRequestDTO request = UserRequestDTO.builder()
                .name("User123")
                .email("user@example.com")
                .password("Pass@123")
                .role(Role.ASSIGNEE)
                .build();

        Set<ConstraintViolation<UserRequestDTO>> violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(v -> "Name can contain only letters, spaces, apostrophes, commas, and hyphens".equals(v.getMessage())));
    }

    @Test
    void shouldAllowAlphabeticNameWithSpaces() {
        UserRequestDTO request = UserRequestDTO.builder()
                .name("Mary-Jane O'Connor")
                .email("user@example.com")
                .password("Pass@123")
                .role(Role.PROJECT_OWNER)
                .build();

        Set<ConstraintViolation<UserRequestDTO>> violations = validator.validate(request);

        assertFalse(violations.stream().anyMatch(v -> "Name can contain only letters, spaces, apostrophes, commas, and hyphens".equals(v.getMessage())));
    }
}
