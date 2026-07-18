package com.example.social_media_service.config;

import com.example.social_media_service.entity.Token;
import com.example.social_media_service.repository.TokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenRepository tokenRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeError(response, 401, "Authorization token required");
            return false;
        }

        String tokenStr = authHeader.substring(7).trim();
        Token token = tokenRepository.findByTokenAndActiveTrue(tokenStr).orElse(null);

        if (token == null) {
            writeError(response, 401, "Invalid or inactive token");
            return false;
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            token.setActive(false);
            tokenRepository.save(token);
            writeError(response, 401, "Token has expired");
            return false;
        }

        request.setAttribute("currentUser", token.getUser());
        return true;
    }

    private void writeError(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        String timestamp = LocalDateTime.now().toString();
        String json = String.format(
                "{\"status\":%d,\"message\":\"%s\",\"timestamp\":\"%s\"}",
                status, message.replace("\"", "\\\""), timestamp);
        response.getWriter().write(json);
    }
}
