package com.fixittogether.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixittogether.dto.ProfileDto;
import com.fixittogether.dto.ProfileUpdateRequest;
import com.fixittogether.dto.RegisterRequest;
import com.fixittogether.dto.UserDto;
import com.fixittogether.entity.User;
import com.fixittogether.exception.ApiException;
import com.fixittogether.repository.UserRepository;

// Business rules for users
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ContributionService contributionService;
    private final FileStorageService fileStorageService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       ContributionService contributionService,
                       FileStorageService fileStorageService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.contributionService = contributionService;
        this.fileStorageService = fileStorageService;
    }

    public UserDto register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        String email = request.email().trim().toLowerCase();
        String username = request.username().trim();

        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "This username is already taken");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setUsername(username);
        user.setEmail(email);
        // Never store the real password, only the BCrypt hash
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        return toDto(userRepository.save(user));
    }

    public UserDto findByEmail(String email) {
        return toDto(getUser(email));
    }

    // The profile page: user details plus contribution numbers
    public ProfileDto getProfile(String email) {
        return toProfile(getUser(email));
    }

    @Transactional
    public ProfileDto updateProfile(String email, ProfileUpdateRequest request) {
        User user = getUser(email);
        String username = request.username().trim();

        // Changing to a username that someone else already has is not allowed
        if (!username.equals(user.getUsername()) && userRepository.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "This username is already taken");
        }

        user.setFullName(request.fullName().trim());
        user.setUsername(username);
        user.setProfileImagePath(fileStorageService.cleanPath(request.profileImagePath()));
        return toProfile(userRepository.save(user));
    }

    // ----- helpers -----

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getFullName(), u.getUsername(), u.getEmail(), u.getProfileImagePath());
    }

    private ProfileDto toProfile(User u) {
        return new ProfileDto(u.getId(), u.getFullName(), u.getUsername(), u.getEmail(),
                u.getProfileImagePath(), u.getCreatedAt(), contributionService.forUser(u.getId()));
    }
}
