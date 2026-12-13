package com.fixittogether.dto;

import java.time.LocalDateTime;

import com.fixittogether.entity.Difficulty;

// What we send to the browser about one tutorial
// "mine" is true when the logged-in user wrote it (so the page can show Edit / Delete)
public record TutorialDto(
        Long id,
        String title,
        String description,
        Long categoryId,
        String categoryName,
        Difficulty difficulty,
        String materials,
        String steps,
        String coverImagePath,
        Long authorId,
        String authorName,
        String authorUsername,
        LocalDateTime createdAt,
        boolean mine) {
}
