package com.fixittogether.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fixittogether.entity.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

    // The feed: newest post first
    List<Post> findAllByOrderByCreatedAtDesc();

    // The 5 newest posts (shown on the dashboard)
    List<Post> findTop5ByOrderByCreatedAtDesc();

    long countByUserId(Long userId);
}
