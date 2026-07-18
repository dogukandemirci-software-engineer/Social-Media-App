package com.example.social_media_service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class LoginResponse {
    private String accessToken;
    private LocalDateTime expiresAt;
    private Long userId;
    private String username;
    private String role;
}
