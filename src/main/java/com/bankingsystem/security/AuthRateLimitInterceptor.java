package com.bankingsystem.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AuthRateLimitInterceptor implements HandlerInterceptor {

    private final Map<String, RequestWindow> windows = new ConcurrentHashMap<>();

    @Value("${security.rate-limit.max-requests:5}")
    private int maxRequests;

    @Value("${security.rate-limit.window-seconds:60}")
    private long windowSeconds;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (!isRateLimitedEndpoint(request)) {
            return true;
        }

        String key = request.getRemoteAddr() + ":" + request.getRequestURI();
        long now = System.currentTimeMillis();
        RequestWindow window = windows.compute(key, (ignored, current) -> {
            if (current == null || now - current.startedAt >= windowSeconds * 1000) {
                return new RequestWindow(now, 1);
            }
            current.count++;
            return current;
        });

        if (window.count > maxRequests) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded\",\"status\":429}");
            return false;
        }
        return true;
    }

    private boolean isRateLimitedEndpoint(HttpServletRequest request) {
        return "POST".equalsIgnoreCase(request.getMethod())
                && ("/api/auth/login".equals(request.getRequestURI())
                || "/api/auth/register".equals(request.getRequestURI()));
    }

    private static final class RequestWindow {
        private final long startedAt;
        private int count;

        private RequestWindow(long startedAt, int count) {
            this.startedAt = startedAt;
            this.count = count;
        }
    }
}
