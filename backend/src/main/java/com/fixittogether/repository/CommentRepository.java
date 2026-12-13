package com.fixittogether.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fixittogether.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // Comments of one post, oldest first
    List<Comment> findByPostIdOrderByCreatedAtAsc(Long postId);

    long countByPostId(Long postId);

    long countByUserId(Long userId);
}
