package com.example.social_media_service.service;

import com.example.social_media_service.dto.LoginRequest;
import com.example.social_media_service.dto.LoginResponse;
import com.example.social_media_service.dto.SignupRequest;
import com.example.social_media_service.dto.UserResponse;
import com.example.social_media_service.entity.Role;
import com.example.social_media_service.entity.Token;
import com.example.social_media_service.entity.User;
import com.example.social_media_service.exception.AppException;
import com.example.social_media_service.repository.TokenRepository;
import com.example.social_media_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.token.expiry-hours:24}")
    private int tokenExpiryHours;

    @Transactional
    public UserResponse signup(SignupRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(HttpStatus.CONFLICT, "Username already taken");
        }
        User user = userRepository.save(User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .build());
        return toUserResponse(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername() != null ? request.getUsername().trim() : "";
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Invalid credentials: User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Invalid credentials: Password mismatch");
        }

        LocalDateTime expiresAt = LocalDateTime.now().plusHours(tokenExpiryHours);
        Token token = tokenRepository.save(Token.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(expiresAt)
                .active(true)
                .build());

        return LoginResponse.builder()
                .accessToken(token.getToken())
                .expiresAt(expiresAt)
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    @Transactional
    public void logout(String tokenStr) {
        Token token = tokenRepository.findByTokenAndActiveTrue(tokenStr)
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Token not found or already inactive"));
        token.setActive(false);
        tokenRepository.save(token);
    }

    public UserResponse getMe(User user) {
        return toUserResponse(user);
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
