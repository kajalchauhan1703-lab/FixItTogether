package com.fixittogether.dto;

import java.time.LocalDateTime;

// One answer as the browser sees it
public record AnswerDto(Long id, String body, String authorName, String authorUsername, LocalDateTime createdAt) {
}
