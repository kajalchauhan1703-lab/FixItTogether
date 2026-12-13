package com.fixittogether.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fixittogether.dto.CategoryDto;
import com.fixittogether.repository.CategoryRepository;

// Business logic for categories
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto> findAll() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(c -> new CategoryDto(c.getId(), c.getName(), c.getIcon()))
                .toList();
    }
}
