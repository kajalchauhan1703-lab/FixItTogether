package com.fixittogether.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fixittogether.dto.AnswerDto;
import com.fixittogether.dto.AnswerRequest;
import com.fixittogether.dto.QuestionDetailDto;
import com.fixittogether.dto.QuestionDto;
import com.fixittogether.dto.QuestionRequest;
import com.fixittogether.service.QuestionService;

import jakarta.validation.Valid;

// GET  /api/questions?search=&categoryId=   list questions
// POST /api/questions                       ask a question
// GET  /api/questions/3                     one question with its answers
// POST /api/questions/3/answers             answer a question
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public List<QuestionDto> getAll(@RequestParam(required = false) String search,
                                    @RequestParam(required = false) Long categoryId) {
        return questionService.findAll(search, categoryId);
    }

    @GetMapping("/{id}")
    public QuestionDetailDto getOne(@PathVariable Long id) {
        return questionService.findById(id);
    }

    @PostMapping
    public ResponseEntity<QuestionDto> create(@Valid @RequestBody QuestionRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(questionService.create(request, principal.getName()));
    }

    @PostMapping("/{id}/answers")
    public ResponseEntity<AnswerDto> answer(@PathVariable Long id,
                                            @Valid @RequestBody AnswerRequest request,
                                            Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(questionService.addAnswer(id, request, principal.getName()));
    }
}
