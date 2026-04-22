package com.zync.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Map<String, WindowCounter> COUNTERS = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String uri = request.getRequestURI();
        if (!isRateLimitedPath(uri)) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = request.getRemoteAddr() + ":" + uri;
        int limit = resolveLimit(uri);
        long windowSeconds = 60;

        WindowCounter counter = COUNTERS.computeIfAbsent(key, k -> new WindowCounter(Instant.now().getEpochSecond(), 0));
        synchronized (counter) {
            long now = Instant.now().getEpochSecond();
            if (now - counter.windowStart >= windowSeconds) {
                counter.windowStart = now;
                counter.count = 0;
            }
            counter.count++;
            if (counter.count > limit) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"code\":\"RATE_LIMITED\",\"message\":\"Too many requests\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isRateLimitedPath(String uri) {
        return uri.startsWith("/api/auth") || uri.startsWith("/api/messages") || uri.contains("/applications");
    }

    private int resolveLimit(String uri) {
        if (uri.startsWith("/api/auth")) {
            return 20;
        }
        if (uri.contains("/applications")) {
            return 40;
        }
        return 120;
    }

    private static class WindowCounter {
        long windowStart;
        int count;

        WindowCounter(long windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
