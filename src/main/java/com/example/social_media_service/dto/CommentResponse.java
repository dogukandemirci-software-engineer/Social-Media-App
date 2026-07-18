package com.example.social_media_service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponse {
    private Long id;
    private String authorUsername;
    private String content;
    private LocalDateTime createdAt;
}
