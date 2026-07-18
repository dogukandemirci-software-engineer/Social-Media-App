package com.example.social_media_service.repository;

import com.example.social_media_service.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByPostIdAndUserId(Long postId, Long userId);
    List<Like> findByUserId(Long userId);
    boolean existsByPostIdAndUserId(Long postId, Long userId);
}
