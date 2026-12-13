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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fixittogether.dto.CommentDto;
import com.fixittogether.dto.CommentRequest;
import com.fixittogether.dto.LikeResponse;
import com.fixittogether.dto.PostDto;
import com.fixittogether.dto.PostRequest;
import com.fixittogether.service.PostService;

import jakarta.validation.Valid;

// GET    /api/posts                  the feed
// POST   /api/posts                  create a post
// DELETE /api/posts/4                delete your own post
// POST   /api/posts/4/like           like or unlike
// POST   /api/posts/4/comments       add a comment
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public List<PostDto> getAll(Principal principal) {
        return postService.findAll(principal.getName());
    }

    @PostMapping
    public ResponseEntity<PostDto> create(@Valid @RequestBody PostRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(request, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id, Principal principal) {
        postService.delete(id, principal.getName());
        return Map.of("message", "Post deleted");
    }

    @PostMapping("/{id}/like")
    public LikeResponse like(@PathVariable Long id, Principal principal) {
        return postService.toggleLike(id, principal.getName());
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentDto> comment(@PathVariable Long id,
                                              @Valid @RequestBody CommentRequest request,
                                              Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.addComment(id, request, principal.getName()));
    }
}
