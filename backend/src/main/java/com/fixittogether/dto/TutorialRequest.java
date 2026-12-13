package com.fixittogether.dto;

import com.fixittogether.entity.Difficulty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The data the create / edit tutorial form sends
public record TutorialRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        @NotNull(message = "Choose a category")
        Long categoryId,

        @NotNull(message = "Choose a difficulty")
        Difficulty difficulty,

        @NotBlank(message = "Required materials are needed")
        @Size(max = 2000, message = "Materials must be at most 2000 characters")
        String materials,

        @NotBlank(message = "Steps are required")
        @Size(max = 10000, message = "Steps are too long")
        String steps,

        // Optional: the path returned by POST /api/uploads
        String coverImagePath) {
}
