package com.fixittogether.dto;

import java.time.LocalDateTime;

// One question as the browser sees it (answerCount is used on the list page)
public record QuestionDto(
        Long id,
        String title,
        String description,
        Long categoryId,
        String categoryName,
        String askerName,
        String askerUsername,
        LocalDateTime createdAt,
        long answerCount) {
}
