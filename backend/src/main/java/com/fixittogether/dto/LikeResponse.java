package com.fixittogether.dto;

// The answer to a like click: is the post liked now, and how many likes does it have?
public record LikeResponse(boolean liked, long likeCount) {
}
