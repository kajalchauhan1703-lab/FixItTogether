package com.fixittogether.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fixittogether.entity.Question;

// Spring builds the SQL from the method names (newest question first)
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);

    List<Question> findByTitleContainingIgnoreCaseAndCategoryIdOrderByCreatedAtDesc(String title, Long categoryId);

    long countByUserId(Long userId);
}
