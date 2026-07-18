package com.example.social_media_service.controller;

import com.example.social_media_service.dto.PostResponse;
import com.example.social_media_service.dto.PostUpdateRequest;
import com.example.social_media_service.entity.User;
import com.example.social_media_service.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponse> createPost(
            @RequestParam(required = false) String description,
            @RequestParam(name = "image", required = false) MultipartFile image,
            HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postService.createPost(user, description, image));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPost(id));
    }

    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Long id,
            @RequestParam(required = false) String description,
            @RequestParam(name = "image", required = false) MultipartFile image,
            HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        PostUpdateRequest updateRequest = new PostUpdateRequest();
        updateRequest.setDescription(description);
        return ResponseEntity.ok(postService.updatePost(id, user, updateRequest, image));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id, HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        postService.deletePost(id, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<Void> viewPost(@PathVariable Long id) {
        postService.incrementViewCount(id);
        return ResponseEntity.noContent().build();
    }
}
