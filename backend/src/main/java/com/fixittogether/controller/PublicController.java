package com.fixittogether.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fixittogether.dto.PublicHomeDto;
import com.fixittogether.service.PublicService;

// GET /api/public/home : open to everyone, used by the landing page
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final PublicService publicService;

    public PublicController(PublicService publicService) {
        this.publicService = publicService;
    }

    @GetMapping("/home")
    public PublicHomeDto home() {
        return publicService.getHome();
    }
}
