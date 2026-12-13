package com.fixittogether.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// The data the answer box sends
public record AnswerRequest(
        @NotBlank(message = "Please write your answer")
        @Size(max = 3000, message = "Answer must be at most 3000 characters")
        String body) {
}
