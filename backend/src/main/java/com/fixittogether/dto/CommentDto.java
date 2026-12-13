package com.fixittogether.dto;

import java.time.LocalDateTime;

public record CommentDto(Long id, String body, String authorName, String authorUsername, String authorImagePath, LocalDateTime createdAt) {
}
