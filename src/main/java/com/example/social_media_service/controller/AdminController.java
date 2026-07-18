package com.example.social_media_service.controller;

import com.example.social_media_service.entity.Role;
import com.example.social_media_service.entity.User;
import com.example.social_media_service.exception.AppException;
import com.example.social_media_service.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser.getRole() != Role.ADMIN) {
            throw new AppException(HttpStatus.FORBIDDEN, "Admin access required");
        }
        userService.adminDeleteUser(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
