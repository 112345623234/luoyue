package org.example.errand.auth;

import org.example.errand.common.RequestContext;
import org.example.errand.config.ErrandProperties;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.Serializable;
import java.util.concurrent.TimeUnit;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Resource
    private RedisTemplate<String, Serializable> redisTemplate;

    @Resource
    private ErrandProperties errandProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        LimitRule rule = resolveRule(request);
        if (rule == null) {
            return true;
        }

        String key = buildKey(request, rule);
        Long count = redisTemplate.opsForValue().increment(key);
        if (count == null) {
            return true;
        }
        if (count == 1L) {
            redisTemplate.expire(key, rule.windowSeconds, TimeUnit.SECONDS);
        }
        if (count > rule.maxRequests) {
            ErrorResponseWriter.write(response, 42901, "TOO_MANY_REQUESTS");
            return false;
        }
        return true;
    }

    private LimitRule resolveRule(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String method = request.getMethod();

        if (HttpMethod.POST.matches(method)
                && ("/api/v1/auth/login".equals(uri) || "/api/v1/auth/register".equals(uri))) {
            return new LimitRule(
                    safeInt(errandProperties.getRateLimit().getLoginWindowSeconds(), 60),
                    safeInt(errandProperties.getRateLimit().getLoginMaxRequests(), 10),
                    "login"
            );
        }

        if (needsWriteLimit(uri, method)) {
            return new LimitRule(
                    safeInt(errandProperties.getRateLimit().getWriteWindowSeconds(), 60),
                    safeInt(errandProperties.getRateLimit().getWriteMaxRequests(), 30),
                    "write"
            );
        }

        return null;
    }

    private boolean needsWriteLimit(String uri, String method) {
        if (!(HttpMethod.POST.matches(method) || HttpMethod.PUT.matches(method) || HttpMethod.DELETE.matches(method))) {
            return false;
        }
        if (uri.startsWith("/api/v1/auth/")) {
            return false;
        }
        if (uri.startsWith("/api/v1/tasks")) {
            return true;
        }
        if ("/api/v1/runners/profile".equals(uri) || "/api/v1/runners/apply".equals(uri)) {
            return true;
        }
        if (uri.startsWith("/api/v1/admin/runner-applications/")) {
            return true;
        }
        return uri.startsWith("/api/v1/super-admin/admins");
    }

    private String buildKey(HttpServletRequest request, LimitRule rule) {
        String principal;
        Long userId = RequestContext.getUserId();
        if (userId != null) {
            principal = "uid:" + userId;
        } else {
            principal = "ip:" + request.getRemoteAddr();
        }
        String prefix = errandProperties.getRateLimit().getRedisPrefix();
        if (prefix == null || prefix.trim().isEmpty()) {
            prefix = "errand:rate:";
        }
        return prefix + rule.scope + ":" + request.getMethod() + ":" + request.getRequestURI() + ":" + principal;
    }

    private int safeInt(Integer value, int defaultValue) {
        if (value == null || value < 1) {
            return defaultValue;
        }
        return value;
    }

    private static class LimitRule {
        private final int windowSeconds;
        private final int maxRequests;
        private final String scope;

        private LimitRule(int windowSeconds, int maxRequests, String scope) {
            this.windowSeconds = windowSeconds;
            this.maxRequests = maxRequests;
            this.scope = scope;
        }
    }
}
