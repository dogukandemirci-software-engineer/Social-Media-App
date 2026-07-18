package com.example.social_media_service.service;

import com.example.social_media_service.dto.CommentResponse;
import com.example.social_media_service.dto.PostResponse;
import com.example.social_media_service.dto.PostUpdateRequest;
import com.example.social_media_service.entity.Post;
import com.example.social_media_service.entity.Role;
import com.example.social_media_service.entity.User;
import com.example.social_media_service.exception.AppException;
import com.example.social_media_service.repository.CommentRepository;
import com.example.social_media_service.repository.PostRepository;
import com.example.social_media_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Transactional
    public PostResponse createPost(User user, String description, MultipartFile image) {
        if (user == null) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "User session not found");
        }

        // Ensure user is attached to current session
        User attachedUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = saveImage(image);
        }

        // Basic XSS protection
        String safeDescription = description != null ? 
                description.replace("<", "&lt;").replace(">", "&gt;") : null;

        Post post = postRepository.save(Post.builder()
                .user(attachedUser)
                .description(safeDescription)
                .imageUrl(imageUrl)
                .viewCount(0)
                .likeCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
        return toPostResponse(post, false);
    }

    @Transactional(readOnly = true)
    public PostResponse getPost(Long id) {
        return toPostResponse(findById(id), true);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(p -> toPostResponse(p, false))
                .collect(Collectors.toList());
    }

    @Transactional
    public PostResponse updatePost(Long postId, User currentUser, PostUpdateRequest request, MultipartFile image) {
        if (currentUser == null) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "User session not found");
        }

        Post post = findById(postId);
        
        // Ensure user is attached and has roles
        User attachedUser = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));
        
        checkOwnerOrAdmin(post, attachedUser);

        if (request.getDescription() != null) {
            // Basic XSS protection
            String safeDescription = request.getDescription().replace("<", "&lt;").replace(">", "&gt;");
            post.setDescription(safeDescription);
        }
        if (image != null && !image.isEmpty()) {
            post.setImageUrl(saveImage(image));
        }
        post.setUpdatedAt(LocalDateTime.now());
        return toPostResponse(postRepository.save(post), false);
    }

    @Transactional
    public void deletePost(Long postId, User currentUser) {
        if (currentUser == null) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "User session not found");
        }
        Post post = findById(postId);
        User attachedUser = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));
        checkOwnerOrAdmin(post, attachedUser);
        postRepository.delete(post);
    }

    @Transactional
    public void incrementViewCount(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new AppException(HttpStatus.NOT_FOUND, "Post not found");
        }
        postRepository.incrementViewCount(postId);
    }

    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    private void checkOwnerOrAdmin(Post post, User user) {
        if (!post.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new AppException(HttpStatus.FORBIDDEN, "Access denied");
        }
    }

    private String saveImage(MultipartFile file) {
        try {
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), dir.resolve(filename));
            return "/uploads/" + filename;
        } catch (IOException e) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save image");
        }
    }

    private PostResponse toPostResponse(Post post, boolean includeComments) {
        List<CommentResponse> comments = null;
        long commentCount;

        if (includeComments) {
            comments = commentRepository.findByPostIdOrderByCreatedAtAsc(post.getId()).stream()
                    .map(c -> CommentResponse.builder()
                            .id(c.getId())
                            .authorUsername(c.getUser().getUsername())
                            .content(c.getContent())
                            .createdAt(c.getCreatedAt())
                            .build())
                    .collect(Collectors.toList());
            commentCount = comments.size();
        } else {
            commentCount = commentRepository.countByPostId(post.getId());
        }

        return PostResponse.builder()
                .id(post.getId())
                .authorUsername(post.getUser().getUsername())
                .description(post.getDescription())
                .imageUrl(post.getImageUrl())
                .likeCount(post.getLikeCount())
                .viewCount(post.getViewCount())
                .commentCount(commentCount)
                .comments(comments)
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}
