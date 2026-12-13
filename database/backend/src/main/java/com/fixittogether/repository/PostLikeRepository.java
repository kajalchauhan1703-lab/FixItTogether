package com.fixittogether.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fixittogether.entity.PostLike;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    long countByPostId(Long postId);

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    Optional<PostLike> findByPostIdAndUserId(Long postId, Long userId);
}
