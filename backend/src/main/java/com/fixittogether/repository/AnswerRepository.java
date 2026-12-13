package com.fixittogether.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fixittogether.entity.Answer;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    // All answers of one question, oldest first
    List<Answer> findByQuestionIdOrderByCreatedAtAsc(Long questionId);

    // How many answers a question has
    long countByQuestionId(Long questionId);

    long countByUserId(Long userId);
}
