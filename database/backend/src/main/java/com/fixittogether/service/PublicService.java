package com.fixittogether.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixittogether.dto.DashboardDto.TutorialSummary;
import com.fixittogether.dto.PublicHomeDto;
import com.fixittogether.dto.PublicHomeDto.CategoryItem;
import com.fixittogether.repository.CategoryRepository;
import com.fixittogether.repository.PostRepository;
import com.fixittogether.repository.QuestionRepository;
import com.fixittogether.repository.TutorialRepository;
import com.fixittogether.repository.UserRepository;

// Numbers and lists for the landing page. All of it comes from the database.
@Service
public class PublicService {

    private final TutorialRepository tutorialRepository;
    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PublicService(TutorialRepository tutorialRepository,
                         CategoryRepository categoryRepository,
                         QuestionRepository questionRepository,
                         PostRepository postRepository,
                         UserRepository userRepository) {
        this.tutorialRepository = tutorialRepository;
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PublicHomeDto getHome() {
        List<TutorialSummary> featured = tutorialRepository.findTop3ByOrderByCreatedAtDesc().stream()
                .map(t -> new TutorialSummary(t.getId(), t.getTitle(), t.getCategory().getName(),
                        t.getDifficulty(), t.getUser().getFullName()))
                .toList();

        List<CategoryItem> categories = categoryRepository.findAll(Sort.by("name")).stream()
                .map(c -> new CategoryItem(c.getId(), c.getName(), c.getIcon(),
                        tutorialRepository.countByCategoryId(c.getId())))
                .toList();

        return new PublicHomeDto(userRepository.count(), tutorialRepository.count(),
                questionRepository.count(), postRepository.count(), featured, categories);
    }
}
