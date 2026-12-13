package com.fixittogether.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fixittogether.dto.ProfileDto;
import com.fixittogether.dto.ProfileUpdateRequest;
import com.fixittogether.service.UserService;

import jakarta.validation.Valid;

// GET /api/users/me : who is logged in, with their contribution numbers
// PUT /api/users/me : change my name or username
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ProfileDto me(Principal principal) {
        // principal.getName() is the email of the logged-in user
        return userService.getProfile(principal.getName());
    }

    @PutMapping("/me")
    public ProfileDto update(@Valid @RequestBody ProfileUpdateRequest request, Principal principal) {
        return userService.updateProfile(principal.getName(), request);
    }
}
