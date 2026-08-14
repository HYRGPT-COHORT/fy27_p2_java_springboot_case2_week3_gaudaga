package com.gaudaga.its.userservice.serviceImpl;

import com.gaudaga.its.userservice.client.IssueServiceClient;
import com.gaudaga.its.userservice.dto.UserRequestDTO;
import com.gaudaga.its.userservice.dto.UserResponseDTO;
import com.gaudaga.its.userservice.entity.User;
import com.gaudaga.its.userservice.enums.Role;
import com.gaudaga.its.userservice.exception.custom.UserAlreadyExistsException;
import com.gaudaga.its.userservice.repository.UserRepo;
import com.gaudaga.its.userservice.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private JwtService jwtService;

    @Mock
    private IssueServiceClient issueServiceClient;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepo, jwtService, issueServiceClient, passwordEncoder);
    }

    @Test
    void createUser_shouldHashPasswordAndReturnCreatedUser() {
        UserRequestDTO request = UserRequestDTO.builder()
                .name("Gautam Daga")
                .email("gautam@example.com")
                .password("Pass@123")
                .profileImage("profile.png")
                .role(Role.PROJECT_OWNER)
                .build();

        when(userRepo.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepo.save(any(User.class))).thenAnswer(invocation -> {
            User toSave = invocation.getArgument(0, User.class);
            toSave.setId(1L);
            return toSave;
        });

        UserResponseDTO response = userService.createUser(request);

        ArgumentCaptor<User> savedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepo).save(savedUserCaptor.capture());
        User savedUser = savedUserCaptor.getValue();

        assertEquals("encoded-password", savedUser.getPassword());
        assertEquals(1L, response.getId());
        assertEquals(request.getName(), response.getName());
        assertEquals(request.getEmail(), response.getEmail());
        assertEquals(request.getProfileImage(), response.getProfileImage());
        assertEquals(request.getRole(), response.getRole());
    }

    @Test
    void createUser_shouldThrowWhenEmailAlreadyExists() {
        UserRequestDTO request = UserRequestDTO.builder()
                .name("Existing User")
                .email("existing@example.com")
                .password("Pass@123")
                .profileImage("profile.png")
                .role(Role.ASSIGNEE)
                .build();

        User existingUser = User.builder()
                .id(99L)
                .name("Existing User")
                .email("existing@example.com")
                .password("encoded-password")
                .role(Role.ASSIGNEE)
                .build();

        when(userRepo.findByEmail(request.getEmail())).thenReturn(Optional.of(existingUser));

        assertThrows(UserAlreadyExistsException.class, () -> userService.createUser(request));

        verify(userRepo, never()).save(any(User.class));
    }
}
