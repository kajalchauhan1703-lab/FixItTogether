package com.fixittogether.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fixittogether.repository.UserRepository;
import com.fixittogether.repository.CategoryRepository;
import com.fixittogether.repository.TutorialRepository;
import com.fixittogether.repository.QuestionRepository;
import com.fixittogether.repository.AnswerRepository;
import com.fixittogether.repository.PostRepository;
import com.fixittogether.repository.PostLikeRepository;
import com.fixittogether.repository.CommentRepository;

// Temporary check for Phase 2: reads every table and counts its rows
@RestController
public class DataCheckController {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TutorialRepository tutorialRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;

    public DataCheckController(UserRepository userRepository,
            CategoryRepository categoryRepository,
            TutorialRepository tutorialRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            PostRepository postRepository,
            PostLikeRepository postLikeRepository,
            CommentRepository commentRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.tutorialRepository = tutorialRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.postRepository = postRepository;
        this.postLikeRepository = postLikeRepository;
        this.commentRepository = commentRepository;
    }

    @GetMapping("/api/data-check")
    public Map<String, Integer> check() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("users", userRepository.findAll().size());
        counts.put("categories", categoryRepository.findAll().size());
        counts.put("tutorials", tutorialRepository.findAll().size());
        counts.put("questions", questionRepository.findAll().size());
        counts.put("answers", answerRepository.findAll().size());
        counts.put("posts", postRepository.findAll().size());
        counts.put("likes", postLikeRepository.findAll().size());
        counts.put("comments", commentRepository.findAll().size());
        return counts;
    }
}
