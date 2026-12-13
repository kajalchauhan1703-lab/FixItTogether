package com.fixittogether.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// The data the "create post" box sends
public record PostRequest(
        @NotBlank(message = "Write something to post")
        @Size(max = 2000, message = "Post must be at most 2000 characters")
        String content,

        // Optional: the path returned by POST /api/uploads
        String imagePath) {
}
