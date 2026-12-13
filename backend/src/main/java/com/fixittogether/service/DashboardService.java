package com.fixittogether.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixittogether.dto.DashboardDto;
import com.fixittogether.dto.DashboardDto.CategoryCount;
import com.fixittogether.dto.DashboardDto.PostSummary;
import com.fixittogether.dto.DashboardDto.TutorialSummary;
import com.fixittogether.entity.User;
import com.fixittogether.exception.ApiException;
import com.fixittogether.repository.CommentRepository;
import com.fixittogether.repository.PostLikeRepository;
import com.fixittogether.repository.PostRepository;
import com.fixittogether.repository.QuestionRepository;
import com.fixittogether.repository.TutorialRepository;
import com.fixittogether.repository.UserRepository;

// Collects the numbers and lists for the dashboard. Everything comes from the database.
@Service
public class DashboardService {

    private final TutorialRepository tutorialRepository;
    private final QuestionRepository questionRepository;
    private final PostRepository postRepository;
    private final PostLikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final ContributionService contributionService;

    public DashboardService(TutorialRepository tutorialRepository,
                            QuestionRepository questionRepository,
                            PostRepository postRepository,
                            PostLikeRepository likeRepository,
                            CommentRepository commentRepository,
                            UserRepository userRepository,
                            ContributionService contributionService) {
        this.tutorialRepository = tutorialRepository;
        this.questionRepository = questionRepository;
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.contributionService = contributionService;
    }

    @Transactional(readOnly = true)
    public DashboardDto getStats(String email) {
        User me = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please login again"));

        List<TutorialSummary> featured = tutorialRepository.findTop3ByOrderByCreatedAtDesc().stream()
                .map(t -> new TutorialSummary(t.getId(), t.getTitle(), t.getCategory().getName(),
                        t.getDifficulty(), t.getUser().getFullName()))
                .toList();

        List<PostSummary> recentPosts = postRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(p -> new PostSummary(p.getId(), p.getContent(), p.getUser().getFullName(), p.getUser().getProfileImagePath(), p.getCreatedAt(),
                        likeRepository.countByPostId(p.getId()),
                        commentRepository.countByPostId(p.getId())))
                .toList();

        // Each row is [category id, category name, tutorial count]
        List<CategoryCount> popular = tutorialRepository.countByCategory().stream()
                .limit(5)
                .map(row -> new CategoryCount(((Number) row[0]).longValue(), (String) row[1], ((Number) row[2]).longValue()))
                .toList();

        return new DashboardDto(
                tutorialRepository.count(),
                questionRepository.count(),
                postRepository.count(),
                userRepository.count(),
                contributionService.forUser(me.getId()),
                featured, recentPosts, popular);
    }
}
