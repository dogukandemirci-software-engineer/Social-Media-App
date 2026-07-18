package com.example.social_media_service.service;

import com.example.social_media_service.entity.Like;
import com.example.social_media_service.entity.Post;
import com.example.social_media_service.entity.User;
import com.example.social_media_service.exception.AppException;
import com.example.social_media_service.repository.LikeRepository;
import com.example.social_media_service.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;

    @Transactional
    public void likePost(Long postId, User user) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Post not found"));

        if (likeRepository.existsByPostIdAndUserId(postId, user.getId())) {
            throw new AppException(HttpStatus.CONFLICT, "Post already liked");
        }

        likeRepository.save(Like.builder()
                .post(post)
                .user(user)
                .build());

        postRepository.incrementLikeCount(postId);
    }

    @Transactional
    public void unlikePost(Long postId, User user) {
        if (!postRepository.existsById(postId)) {
            throw new AppException(HttpStatus.NOT_FOUND, "Post not found");
        }

        Like like = likeRepository.findByPostIdAndUserId(postId, user.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Like not found"));

        likeRepository.delete(like);
        postRepository.decrementLikeCount(postId);
    }
}
