package com.fixittogether.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fixittogether.entity.User;

// Besides the ready-made methods, Spring builds these three from their names
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
