package com.example.social_media_service;

import com.example.social_media_service.dto.LoginRequest;
import com.example.social_media_service.dto.SignupRequest;
import com.example.social_media_service.entity.User;
import com.example.social_media_service.repository.UserRepository;
import com.example.social_media_service.service.AuthService;
import com.example.social_media_service.service.PostService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ReproTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private PostService postService;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testSignupAndLogin() {
        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser_repro");
        signup.setPassword("TestPass123!");
        
        authService.signup(signup);
        
        LoginRequest login = new LoginRequest();
        login.setUsername("testuser_repro");
        login.setPassword("TestPass123!");
        
        assertDoesNotThrow(() -> authService.login(login));
    }

    @Test
    public void testCreatePostWithLargePayload() {
        User user = userRepository.findByUsername("admin").orElse(null);
        assertNotNull(user);
        
        StringBuilder largeDescription = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            largeDescription.append("description ");
        }
        // ~120KB payload
        
        MockMultipartFile file = new MockMultipartFile("image", "test.jpg", "image/jpeg", "test data".getBytes());
        
        assertDoesNotThrow(() -> postService.createPost(user, largeDescription.toString(), file));
    }
}
