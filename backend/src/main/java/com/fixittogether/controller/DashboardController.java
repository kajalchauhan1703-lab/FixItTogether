package com.fixittogether.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fixittogether.dto.DashboardDto;
import com.fixittogether.service.DashboardService;

// GET /api/dashboard/stats
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public DashboardDto stats(Principal principal) {
        return dashboardService.getStats(principal.getName());
    }
}
