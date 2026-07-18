package com.example.social_media_service.repository;

import com.example.social_media_service.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenAndActiveTrue(String token);

    @Modifying
    @Transactional
    @Query("UPDATE Token t SET t.active = false WHERE t.user.id = :userId AND t.active = true")
    void deactivateAllUserTokens(Long userId);
}
