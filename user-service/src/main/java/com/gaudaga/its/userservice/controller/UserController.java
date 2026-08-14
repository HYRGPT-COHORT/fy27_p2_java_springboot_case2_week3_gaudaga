package com.gaudaga.its.userservice.controller;

import com.gaudaga.its.userservice.dto.AuthResponseDTO;
import com.gaudaga.its.userservice.dto.UserIssuesResponseDTO;
import com.gaudaga.its.userservice.dto.UserLoginRequestDTO;
import com.gaudaga.its.userservice.dto.UserRequestDTO;
import com.gaudaga.its.userservice.dto.UserResponseDTO;
import com.gaudaga.its.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
/**
 * Handles UserController responsibilities.
 */
@Tag(name = "User Service", description = "APIs for managing users")
public class UserController {

    private final UserService userService;

    /**
     * Creates controller with injected user service.
     *
     * @param userService user service implementation
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Handles GET /api/users.
     *
     * @return all users
     */
    @GetMapping
    @Operation(summary = "Retrieve all users")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Handles POST /api/users.
     *
     * @param userRequestDTO signup request body
     * @return creation confirmation payload
     */
    @PostMapping
    @Operation(summary = "Create a new user (Sign Up)")
    public ResponseEntity<Map<String, String>> createUser(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        userService.createUser(userRequestDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Your account is created successfully",
                        "login", "/api/users/login"
                ));
    }

    /**
     * Handles POST /api/users/login.
     *
     * @param userLoginRequestDTO login request body
     * @return JWT auth response
     */
    @PostMapping("/login")
    @Operation(summary = "Authenticate a user (Login)")
    public ResponseEntity<AuthResponseDTO> loginUser(@Valid @RequestBody UserLoginRequestDTO userLoginRequestDTO) {
        return ResponseEntity.ok(userService.loginUser(userLoginRequestDTO));
    }

    /**
     * Handles GET /api/users/{userId}.
     *
     * @param userId user id path parameter
     * @return user details
     */
    @GetMapping("/{userId}")
    @Operation(summary = "Retrieve a specific user by ID")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    /**
     * Handles GET /api/users/{userId}/issues.
     *
     * @param userId user id path parameter
     * @return user details plus assigned issues
     */
    @GetMapping("/{userId}/issues")
    @Operation(summary = "Retrieve issues assigned to a user by user ID (inter-service)")
    public ResponseEntity<UserIssuesResponseDTO> getIssuesByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserIssues(userId));
    }

    /**
     * Handles GET /api/users/username/{username}/issues.
     *
     * @param username user email in path form
     * @return user details plus assigned issues
     */
    @GetMapping("/username/{username}/issues")
    @Operation(summary = "Retrieve issues assigned to a user by username/email (inter-service)")
    public ResponseEntity<UserIssuesResponseDTO> getIssuesByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getUserIssuesByEmail(username));
    }
}
