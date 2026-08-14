package com.gaudaga.its.userservice.serviceImpl;

import com.gaudaga.its.userservice.dto.AuthResponseDTO;
import com.gaudaga.its.userservice.dto.IssueSummaryDTO;
import com.gaudaga.its.userservice.dto.UserLoginRequestDTO;
import com.gaudaga.its.userservice.dto.UserIssuesResponseDTO;
import com.gaudaga.its.userservice.dto.UserRequestDTO;
import com.gaudaga.its.userservice.dto.UserResponseDTO;
import com.gaudaga.its.userservice.client.IssueServiceClient;
import com.gaudaga.its.userservice.entity.User;
import com.gaudaga.its.userservice.exception.custom.InvalidCredentialsException;
import com.gaudaga.its.userservice.exception.custom.UserAlreadyExistsException;
import com.gaudaga.its.userservice.exception.custom.UserNotFoundException;
import com.gaudaga.its.userservice.repository.UserRepo;
import com.gaudaga.its.userservice.security.JwtService;
import com.gaudaga.its.userservice.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Handles UserServiceImpl responsibilities.
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Pattern BCRYPT_HASH_PATTERN = Pattern.compile("^\\$2[aby]\\$\\d\\d\\$[./A-Za-z0-9]{53}$");

    private final UserRepo userRepo;
    private final JwtService jwtService;
    private final IssueServiceClient issueServiceClient;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates service with required repositories and clients.
     */
    public UserServiceImpl(
            UserRepo userRepo,
            JwtService jwtService,
            IssueServiceClient issueServiceClient,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepo = userRepo;
        this.jwtService = jwtService;
        this.issueServiceClient = issueServiceClient;
        this.passwordEncoder = passwordEncoder;
    }
  
    /**
     * Retrieves all users.
     *
     * @return list of users
     */
    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepo.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    /**
     * Creates a user with BCrypt-hashed password.
     *
     * @param dto signup payload
     * @return created user details
     */
    @Override
    public UserResponseDTO createUser(UserRequestDTO dto) {
        if (userRepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("User with email " + dto.getEmail() + " already exists");
        }

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .profileImage(dto.getProfileImage())
                .role(dto.getRole())
                .build();

        User savedUser = userRepo.save(user);
        return toResponseDTO(savedUser);
    }

    /**
     * Authenticates a user and returns JWT token payload on success.
     * Supports both BCrypt-hashed credentials and one-time migration from legacy plaintext rows.
     */
    @Override
    public AuthResponseDTO loginUser(UserLoginRequestDTO dto) {
        User user = userRepo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new UserNotFoundException("No account found with email: " + dto.getEmail()));

        if (!isPasswordValidAndMigrateLegacyIfNeeded(user, dto.getPassword())) {
            throw new InvalidCredentialsException("Invalid password");
        }

        return AuthResponseDTO.builder()
                .tokenType("Bearer")
                .accessToken(jwtService.generateToken(user))
                .expiresIn(jwtService.getExpirationInMillis())
                .user(toResponseDTO(user))
                .build();
    }

    /**
     * Retrieves user by id.
     *
     * @param userId user id
     * @return user details
     */
    @Override
    public UserResponseDTO getUserById(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        return toResponseDTO(user);
    }

    /**
     * Retrieves user and assigned issues by user id.
     *
     * @param userId user id
     * @return composite user+issues response
     */
    @Override
    public UserIssuesResponseDTO getUserIssues(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        return buildUserIssuesResponse(user);
    }

    /**
     * Retrieves user and assigned issues by email.
     *
     * @param email user email
     * @return composite user+issues response
     */
    @Override
    public UserIssuesResponseDTO getUserIssuesByEmail(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        return buildUserIssuesResponse(user);
    }

    // ── Helper: converts User entity → UserResponseDTO ──────────────────────
    private UserResponseDTO toResponseDTO(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .profileImage(user.getProfileImage())
                .role(user.getRole())
                .build();
    }

    private UserIssuesResponseDTO buildUserIssuesResponse(User user) {
        IssueSummaryDTO[] issuesArray = issueServiceClient.getIssuesByAssigneeId(user.getId());
        List<IssueSummaryDTO> issues = issuesArray == null ? List.of() : List.of(issuesArray);

        return UserIssuesResponseDTO.builder()
                .user(toResponseDTO(user))
                .issues(issues)
                .build();
    }

    /**
     * Validates the provided raw password against stored credentials.
     * If stored value is legacy plaintext and matches, it is immediately migrated to BCrypt hash.
     */
    private boolean isPasswordValidAndMigrateLegacyIfNeeded(User user, String rawPassword) {
        String storedPassword = user.getPassword();

        if (storedPassword == null || storedPassword.isBlank()) {
            return false;
        }

        if (BCRYPT_HASH_PATTERN.matcher(storedPassword).matches()) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }

        if (!storedPassword.equals(rawPassword)) {
            return false;
        }

        // One-time legacy migration: plaintext password is replaced with BCrypt hash after successful login.
        user.setPassword(passwordEncoder.encode(rawPassword));
        userRepo.save(user);
        return true;
    }
}
