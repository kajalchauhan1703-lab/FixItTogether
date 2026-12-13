package com.fixittogether.dto;

import java.time.LocalDateTime;

// Everything the profile page and the sidebar need about the logged-in user
public record ProfileDto(
        Long id,
        String fullName,
        String username,
        String email,
        String profileImagePath,
        LocalDateTime createdAt,
        ContributionDto contribution) {
}
