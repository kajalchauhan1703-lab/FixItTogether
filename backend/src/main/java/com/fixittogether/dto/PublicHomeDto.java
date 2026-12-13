package com.fixittogether.dto;

import java.util.List;

// What the public landing page shows (no login needed)
public record PublicHomeDto(
        long members,
        long tutorials,
        long questions,
        long posts,
        List<DashboardDto.TutorialSummary> featuredTutorials,
        List<CategoryItem> categories) {

    public record CategoryItem(Long id, String name, String icon, long tutorialCount) {
    }
}
