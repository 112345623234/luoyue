package org.example.errand.auth;

import org.example.errand.config.ErrandProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import javax.servlet.http.HttpServletRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IdempotencyInterceptorScopeTest {

    @Test
    void preHandle_shouldSkipForAuthPostWithoutIdempotencyKey() throws Exception {
        IdempotencyInterceptor interceptor = buildInterceptorWithMocks(true);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        Assertions.assertTrue(allowed);
    }

    @Test
    void preHandle_shouldRejectTaskPostWithoutIdempotencyKey() throws Exception {
        IdempotencyInterceptor interceptor = buildInterceptorWithMocks(true);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/tasks");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        Assertions.assertFalse(allowed);
        Assertions.assertEquals(400, response.getStatus());
    }

    @Test
    void preHandle_shouldAllowTaskPostWithIdempotencyKeyWhenFirstSeen() throws Exception {
        IdempotencyInterceptor interceptor = buildInterceptorWithMocks(true);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/tasks/1/grab");
        request.addHeader("Idempotency-Key", "k-1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        Assertions.assertTrue(allowed);
    }

    private IdempotencyInterceptor buildInterceptorWithMocks(boolean setIfAbsentResult) {
        IdempotencyInterceptor interceptor = new IdempotencyInterceptor();

        ErrandProperties props = new ErrandProperties();
        ErrandProperties.Headers headers = new ErrandProperties.Headers();
        headers.setIdempotencyKey("Idempotency-Key");
        props.setHeaders(headers);
        ErrandProperties.Idempotency idem = new ErrandProperties.Idempotency();
        idem.setRedisPrefix("idem:");
        idem.setTtlHours(24);
        props.setIdempotency(idem);

        RedisTemplate<String, java.io.Serializable> redisTemplate = mock(RedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, java.io.Serializable> ops = (ValueOperations<String, java.io.Serializable>) mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(ops);
        when(ops.setIfAbsent(anyString(), any(), anyLong(), any())).thenReturn(setIfAbsentResult);

        ReflectionTestUtils.setField(interceptor, "errandProperties", props);
        ReflectionTestUtils.setField(interceptor, "redisTemplate", redisTemplate);
        return interceptor;
    }
}
