package com.fixittogether.dto;

import jakarta.validation.constraints.NotBlank;

// The data the login form sends
public record LoginRequest(
        @NotBlank(message = "Email is required") String email,
        @NotBlank(message = "Password is required") String password) {
}
