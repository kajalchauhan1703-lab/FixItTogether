package com.fixittogether.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fixittogether.entity.Difficulty;

// Everything the dashboard shows, in one response
public record DashboardDto(
        long totalTutorials,
        long totalQuestions,
        long totalPosts,
        long totalMembers,
        ContributionDto mine,
        List<TutorialSummary> featuredTutorials,
        List<PostSummary> recentPosts,
        List<CategoryCount> popularCategories) {

    public record TutorialSummary(Long id, String title, String categoryName, Difficulty difficulty, String authorName) {
    }

    public record PostSummary(Long id, String content, String authorName, String authorImagePath, LocalDateTime createdAt,
                              long likeCount, long commentCount) {
    }

    public record CategoryCount(Long id, String name, long tutorialCount) {
    }
}
