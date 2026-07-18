package com.example.social_media_service.controller;

import com.example.social_media_service.dto.CommentRequest;
import com.example.social_media_service.dto.CommentResponse;
import com.example.social_media_service.entity.User;
import com.example.social_media_service.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/api/posts/{id}/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request,
            HttpServletRequest httpRequest) {
        User user = (User) httpRequest.getAttribute("currentUser");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.addComment(id, user, request));
    }

    @GetMapping("/api/posts/{id}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(commentService.getComments(id));
    }

    @DeleteMapping("/api/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id, HttpServletRequest httpRequest) {
        User user = (User) httpRequest.getAttribute("currentUser");
        commentService.deleteComment(id, user);
        return ResponseEntity.noContent().build();
    }
}
