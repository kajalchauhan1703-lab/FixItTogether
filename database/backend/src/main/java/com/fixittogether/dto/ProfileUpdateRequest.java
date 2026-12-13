package com.fixittogether.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// The data the "edit profile" form sends (email stays fixed because it is used to log in)
public record ProfileUpdateRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name is too long")
        String fullName,

        @NotBlank(message = "Username is required")
        @Pattern(regexp = "^[A-Za-z0-9_]{3,30}$",
                 message = "Username must be 3 to 30 letters, numbers or underscores")
        String username,

        // Optional: the path returned by POST /api/uploads
        String profileImagePath) {
}
