package com.fixittogether.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fixittogether.entity.Category;

// Gives us save, findById, findAll and delete without writing any SQL
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
