package com.fixittogether.dto;

import java.time.LocalDateTime;
import java.util.List;

// One post of the feed with its counts and comments.
// likedByMe and mine depend on who is logged in.
public record PostDto(
        Long id,
        String content,
        String imagePath,
        Long authorId,
        String authorName,
        String authorUsername,
        String authorImagePath,
        LocalDateTime createdAt,
        long likeCount,
        long commentCount,
        boolean likedByMe,
        boolean mine,
        List<CommentDto> comments) {
}
