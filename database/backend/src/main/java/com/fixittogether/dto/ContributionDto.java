package com.fixittogether.dto;

// How much one user has contributed. Points are calculated, not stored:
// tutorial = 10, answer = 5, post = 3, question = 2, comment = 1
public record ContributionDto(long tutorials, long questions, long answers, long posts, long comments, long points) {
}
