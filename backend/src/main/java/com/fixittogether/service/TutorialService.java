package com.fixittogether.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixittogether.dto.TutorialDto;
import com.fixittogether.dto.TutorialRequest;
import com.fixittogether.entity.Category;
import com.fixittogether.entity.Tutorial;
import com.fixittogether.entity.User;
import com.fixittogether.exception.ApiException;
import com.fixittogether.repository.CategoryRepository;
import com.fixittogether.repository.TutorialRepository;
import com.fixittogether.repository.UserRepository;

// All the rules for tutorials: who may edit, what is valid, and the search.
// @Transactional keeps the database connection open while we read the related user and category.
@Service
public class TutorialService {

    private final TutorialRepository tutorialRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public TutorialService(TutorialRepository tutorialRepository,
                           CategoryRepository categoryRepository,
                           UserRepository userRepository,
                           FileStorageService fileStorageService) {
        this.tutorialRepository = tutorialRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<TutorialDto> findAll(String search, Long categoryId, String email) {
        String text = (search == null) ? "" : search.trim();

        List<Tutorial> tutorials = (categoryId == null)
                ? tutorialRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(text)
                : tutorialRepository.findByTitleContainingIgnoreCaseAndCategoryIdOrderByCreatedAtDesc(text, categoryId);

        return tutorials.stream().map(t -> toDto(t, email)).toList();
    }

    @Transactional(readOnly = true)
    public TutorialDto findById(Long id, String email) {
        return toDto(getTutorial(id), email);
    }

    @Transactional
    public TutorialDto create(TutorialRequest request, String email) {
        User author = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please login again"));

        Tutorial tutorial = new Tutorial();
        tutorial.setUser(author);
        copyFields(tutorial, request);

        return toDto(tutorialRepository.save(tutorial), email);
    }

    @Transactional
    public TutorialDto update(Long id, TutorialRequest request, String email) {
        Tutorial tutorial = getTutorial(id);
        checkOwner(tutorial, email);
        copyFields(tutorial, request);
        return toDto(tutorialRepository.save(tutorial), email);
    }

    @Transactional
    public void delete(Long id, String email) {
        Tutorial tutorial = getTutorial(id);
        checkOwner(tutorial, email);
        tutorialRepository.delete(tutorial);
    }

    // ----- helpers -----

    private Tutorial getTutorial(Long id) {
        return tutorialRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tutorial not found"));
    }

    // Only the writer may change or delete a tutorial
    private void checkOwner(Tutorial tutorial, String email) {
        if (!tutorial.getUser().getEmail().equals(email)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only change your own tutorials");
        }
    }

    private void copyFields(Tutorial tutorial, TutorialRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Category does not exist"));

        tutorial.setTitle(request.title().trim());
        tutorial.setDescription(request.description().trim());
        tutorial.setCategory(category);
        tutorial.setDifficulty(request.difficulty());
        tutorial.setMaterials(request.materials().trim());
        tutorial.setSteps(request.steps().trim());
        tutorial.setCoverImagePath(fileStorageService.cleanPath(request.coverImagePath()));
    }

    private TutorialDto toDto(Tutorial t, String email) {
        User author = t.getUser();
        return new TutorialDto(
                t.getId(), t.getTitle(), t.getDescription(),
                t.getCategory().getId(), t.getCategory().getName(),
                t.getDifficulty(), t.getMaterials(), t.getSteps(), t.getCoverImagePath(),
                author.getId(), author.getFullName(), author.getUsername(),
                t.getCreatedAt(),
                author.getEmail().equals(email));
    }
}
