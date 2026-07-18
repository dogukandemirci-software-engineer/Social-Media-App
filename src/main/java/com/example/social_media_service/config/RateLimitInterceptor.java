package com.example.social_media_service.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final Map<String, RequestInfo> requestCounts = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS = 10;
    private static final int WINDOW_SECONDS = 60;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String ip = request.getRemoteAddr();
        long now = System.currentTimeMillis() / 1000;

        RequestInfo info = requestCounts.compute(ip, (k, v) -> {
            if (v == null || now - v.startTime > WINDOW_SECONDS) {
                return new RequestInfo(now, new AtomicInteger(1));
            }
            v.count.incrementAndGet();
            return v;
        });

        if (info.count.get() > MAX_REQUESTS) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(String.format(
                    "{\"status\":429,\"message\":\"Too many requests. Please try again later.\",\"timestamp\":\"%s\"}",
                    LocalDateTime.now()));
            return false;
        }

        return true;
    }

    private static class RequestInfo {
        long startTime;
        AtomicInteger count;

        RequestInfo(long startTime, AtomicInteger count) {
            this.startTime = startTime;
            this.count = count;
        }
    }
}
