package com.fixittogether.dto;

// What we send to the browser about a user. There is NO password here on purpose.
public record UserDto(Long id, String fullName, String username, String email, String profileImagePath) {
}
