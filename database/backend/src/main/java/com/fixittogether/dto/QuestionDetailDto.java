package com.fixittogether.dto;

import java.util.List;

// A question together with all its answers (for the details page)
public record QuestionDetailDto(QuestionDto question, List<AnswerDto> answers) {
}
