package com.example.interfaces.interceptor;

import com.example.common.base.Result;
import com.example.domain.ticket.constant.TicketConstants;
import com.example.infrastructure.config.BusinessMetrics;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;
import java.util.concurrent.TimeUnit;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final BusinessMetrics businessMetrics;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();

        if (!uri.contains("/api/ticket/grab")) {
            return true;
        }

        String userId = request.getHeader("Authorization");
        if (userId == null || userId.isEmpty()) {
            userId = getIpAddress(request);
        }

        String limitKey = "limit:grab:" + userId;
        long now = System.currentTimeMillis();
        long windowStart = now - TicketConstants.RATE_LIMIT_WINDOW_SECONDS * 1000;

        synchronized (this) {
            redisTemplate.opsForZSet().removeRangeByScore(limitKey, 0, windowStart);

            Long count = redisTemplate.opsForZSet().zCard(limitKey);

            if (count != null && count >= TicketConstants.RATE_LIMIT_THRESHOLD) {
                log.warn("限流触发：userId={}, ip={}", userId, getIpAddress(request));

                businessMetrics.recordRateLimit(userId);

                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(429);

                PrintWriter writer = response.getWriter();
                Result<Void> result = Result.fail(429, "请求过于频繁，请稍后再试");
                writer.write(objectMapper.writeValueAsString(result));
                writer.flush();

                return false;
            }

            redisTemplate.opsForZSet().add(limitKey, String.valueOf(now), now);
            redisTemplate.expire(limitKey, 2, TimeUnit.SECONDS);
        }

        return true;
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
