package com.gaudaga.its.userservice.service;

import com.gaudaga.its.userservice.dto.AuthResponseDTO;
import com.gaudaga.its.userservice.dto.UserIssuesResponseDTO;
import com.gaudaga.its.userservice.dto.UserLoginRequestDTO;
import com.gaudaga.its.userservice.dto.UserRequestDTO;
import com.gaudaga.its.userservice.dto.UserResponseDTO;

import java.util.List;

/**
 * Defines the contract for UserService.
 */
public interface UserService {

    /**
     * Retrieves all users.
     *
     * @return list of user response DTOs
     */
    List<UserResponseDTO> getAllUsers();

    /**
     * Creates a new user account.
     *
     * @param userRequestDTO incoming signup payload
     * @return created user details
     */
    UserResponseDTO createUser(UserRequestDTO userRequestDTO);

    /**
     * Authenticates a user and returns token payload.
     *
     * @param userLoginRequestDTO login request data
     * @return auth response with JWT token
     */
    AuthResponseDTO loginUser(UserLoginRequestDTO userLoginRequestDTO);

    /**
     * Retrieves a user by id.
     *
     * @param userId unique user id
     * @return user details
     */
    UserResponseDTO getUserById(Long userId);

    /**
     * Retrieves user details and issues assigned to that user.
     *
     * @param userId unique user id
     * @return composite response containing user and issues
     */
    UserIssuesResponseDTO getUserIssues(Long userId);

    /**
     * Retrieves user details and assigned issues using email.
     *
     * @param email user email
     * @return composite response containing user and issues
     */
    UserIssuesResponseDTO getUserIssuesByEmail(String email);
}
