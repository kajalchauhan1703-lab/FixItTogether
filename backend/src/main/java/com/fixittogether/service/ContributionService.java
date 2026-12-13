package com.fixittogether.service;

import org.springframework.stereotype.Service;

import com.fixittogether.dto.ContributionDto;
import com.fixittogether.repository.AnswerRepository;
import com.fixittogether.repository.CommentRepository;
import com.fixittogether.repository.PostRepository;
import com.fixittogether.repository.QuestionRepository;
import com.fixittogether.repository.TutorialRepository;

// Counts what a user has done and turns it into contribution points
@Service
public class ContributionService {

    private static final int TUTORIAL_POINTS = 10;
    private static final int ANSWER_POINTS = 5;
    private static final int POST_POINTS = 3;
    private static final int QUESTION_POINTS = 2;
    private static final int COMMENT_POINTS = 1;

    private final TutorialRepository tutorialRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public ContributionService(TutorialRepository tutorialRepository,
                               QuestionRepository questionRepository,
                               AnswerRepository answerRepository,
                               PostRepository postRepository,
                               CommentRepository commentRepository) {
        this.tutorialRepository = tutorialRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public ContributionDto forUser(Long userId) {
        long tutorials = tutorialRepository.countByUserId(userId);
        long questions = questionRepository.countByUserId(userId);
        long answers = answerRepository.countByUserId(userId);
        long posts = postRepository.countByUserId(userId);
        long comments = commentRepository.countByUserId(userId);

        long points = tutorials * TUTORIAL_POINTS + answers * ANSWER_POINTS + posts * POST_POINTS
                + questions * QUESTION_POINTS + comments * COMMENT_POINTS;

        return new ContributionDto(tutorials, questions, answers, posts, comments, points);
    }
}
