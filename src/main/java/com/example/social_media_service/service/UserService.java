package com.example.social_media_service.service;

import com.example.social_media_service.dto.PasswordUpdateRequest;
import com.example.social_media_service.dto.UserResponse;
import com.example.social_media_service.entity.Like;
import com.example.social_media_service.entity.Role;
import com.example.social_media_service.entity.User;
import com.example.social_media_service.exception.AppException;
import com.example.social_media_service.repository.LikeRepository;
import com.example.social_media_service.repository.PostRepository;
import com.example.social_media_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));
        return toUserResponse(user);
    }

    @Transactional
    public void updatePassword(User currentUser, PasswordUpdateRequest request) {
        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPassword())) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
    }

    @Transactional
    public void deleteMe(User currentUser) {
        deleteWithLikeCleanup(currentUser);
    }

    @Transactional
    public void adminDeleteUser(Long userId, User admin) {
        if (admin.getRole() != Role.ADMIN) {
            throw new AppException(HttpStatus.FORBIDDEN, "Admin access required");
        }
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));
        deleteWithLikeCleanup(target);
    }

    private void deleteWithLikeCleanup(User user) {
        List<Like> likes = likeRepository.findByUserId(user.getId());
        likes.forEach(like -> postRepository.decrementLikeCount(like.getPost().getId()));
        userRepository.delete(user);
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
