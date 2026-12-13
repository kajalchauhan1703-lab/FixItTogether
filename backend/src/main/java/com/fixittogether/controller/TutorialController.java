package com.fixittogether.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fixittogether.dto.TutorialDto;
import com.fixittogether.dto.TutorialRequest;
import com.fixittogether.service.TutorialService;

import jakarta.validation.Valid;

// GET    /api/tutorials?search=tap&categoryId=1   list, search, filter
// GET    /api/tutorials/5                        one tutorial
// POST   /api/tutorials                          create
// PUT    /api/tutorials/5                        edit (owner only)
// DELETE /api/tutorials/5                        delete (owner only)
@RestController
@RequestMapping("/api/tutorials")
public class TutorialController {

    private final TutorialService tutorialService;

    public TutorialController(TutorialService tutorialService) {
        this.tutorialService = tutorialService;
    }

    @GetMapping
    public List<TutorialDto> getAll(@RequestParam(required = false) String search,
                                    @RequestParam(required = false) Long categoryId,
                                    Principal principal) {
        return tutorialService.findAll(search, categoryId, principal.getName());
    }

    @GetMapping("/{id}")
    public TutorialDto getOne(@PathVariable Long id, Principal principal) {
        return tutorialService.findById(id, principal.getName());
    }

    @PostMapping
    public ResponseEntity<TutorialDto> create(@Valid @RequestBody TutorialRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tutorialService.create(request, principal.getName()));
    }

    @PutMapping("/{id}")
    public TutorialDto update(@PathVariable Long id, @Valid @RequestBody TutorialRequest request, Principal principal) {
        return tutorialService.update(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id, Principal principal) {
        tutorialService.delete(id, principal.getName());
        return Map.of("message", "Tutorial deleted");
    }
}
