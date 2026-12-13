package com.fixittogether.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// The data the comment box sends
public record CommentRequest(
        @NotBlank(message = "Write a comment first")
        @Size(max = 1000, message = "Comment must be at most 1000 characters")
        String body) {
}
