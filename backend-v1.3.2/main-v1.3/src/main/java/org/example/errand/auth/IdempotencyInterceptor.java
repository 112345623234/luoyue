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
public class IdempotencyInterceptor implements HandlerInterceptor {

    @Resource
    private RedisTemplate<String, Serializable> redisTemplate;

    @Resource
    private ErrandProperties errandProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        if (HttpMethod.GET.matches(method) || HttpMethod.OPTIONS.matches(method)) {
            return true;
        }

        if (!needsIdempotency(request)) {
            return true;
        }

        String idemKey = request.getHeader(errandProperties.getHeaders().getIdempotencyKey());
        if (idemKey == null || idemKey.trim().isEmpty()) {
            ErrorResponseWriter.write(response, 40001, "Idempotency-Key is required");
            return false;
        }

        Long userId = RequestContext.getUserId();
        String redisKey = errandProperties.getIdempotency().getRedisPrefix() + method + ":" + request.getRequestURI() + ":" + userId + ":" + idemKey;
        Boolean first = redisTemplate.opsForValue().setIfAbsent(
                redisKey,
                "1",
                errandProperties.getIdempotency().getTtlHours(),
                TimeUnit.HOURS
        );
        if (!Boolean.TRUE.equals(first)) {
            ErrorResponseWriter.write(response, 40912, "DUPLICATE_REQUEST");
            return false;
        }
        return true;
    }

    private boolean needsIdempotency(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String method = request.getMethod();

        if (HttpMethod.POST.matches(method)) {
            if (uri.startsWith("/api/v1/tasks")) {
                return true;
            }
            if ("/api/v1/runners/profile".equals(uri) || "/api/v1/runners/apply".equals(uri)) {
                return true;
            }
            if (uri.startsWith("/api/v1/admin/runner-applications/")) {
                return true;
            }
            if (uri.startsWith("/api/v1/super-admin/admins")) {
                return true;
            }
        }

        return HttpMethod.PUT.matches(method) || HttpMethod.DELETE.matches(method);
    }
}
