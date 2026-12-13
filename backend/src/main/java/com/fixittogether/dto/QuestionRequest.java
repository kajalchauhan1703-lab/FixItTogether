package com.fixittogether.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The data the "Ask a Question" form sends
public record QuestionRequest(
        @NotBlank(message = "Question title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,

        @NotBlank(message = "Please describe your problem")
        @Size(max = 3000, message = "Description must be at most 3000 characters")
        String description,

        @NotNull(message = "Choose a category")
        Long categoryId) {
}
