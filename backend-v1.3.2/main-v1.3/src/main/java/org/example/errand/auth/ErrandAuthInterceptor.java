package org.example.errand.auth;

import org.example.errand.common.RequestContext;
import org.example.errand.config.ErrandProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class ErrandAuthInterceptor implements HandlerInterceptor {

    @Resource
    private TokenStoreService tokenStoreService;

    @Resource
    private ErrandProperties errandProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // CORS 预检请求不校验 token（OPTIONS 请求不携带 Authorization 头）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader(errandProperties.getHeaders().getAuthorization());
        String prefix = errandProperties.getHeaders().getAuthorizationPrefix();

        // 无需认证的公开接口：GET 任务大厅 + GET 任务详情
        if (isPublicGet(request)) {
            if (authHeader != null && authHeader.startsWith(prefix)) {
                String token = authHeader.substring(prefix.length());
                TokenUser tokenUser = tokenStoreService.parseToken(token);
                if (tokenUser != null && tokenUser.getUserId() != null) {
                    RequestContext.setUserId(tokenUser.getUserId());
                    RequestContext.setRole(tokenUser.getRole());
                    RequestContext.setTerminal(tokenUser.getTerminal());
                }
            }
            return true;
        }

        if (authHeader == null || !authHeader.startsWith(prefix)) {
            ErrorResponseWriter.write(response, 40101, "UNAUTHORIZED");
            return false;
        }
        String token = authHeader.substring(prefix.length());
        TokenUser tokenUser = tokenStoreService.parseToken(token);
        if (tokenUser == null || tokenUser.getUserId() == null) {
            ErrorResponseWriter.write(response, 40101, "UNAUTHORIZED");
            return false;
        }
        RequestContext.setUserId(tokenUser.getUserId());
        RequestContext.setRole(tokenUser.getRole());
        RequestContext.setTerminal(tokenUser.getTerminal());
        response.setHeader(errandProperties.getHeaders().getUserRole(), tokenUser.getRole());
        return true;
    }

    /** 公开可访问的 GET 接口：任务大厅 + 任务详情 */
    private boolean isPublicGet(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        if ("/api/v1/tasks/open".equals(uri)) {
            return true;
        }
        // GET /api/v1/tasks/{taskId} — 纯数字路径段为任务详情
        if (uri.matches("^/api/v1/tasks/\\d+$")) {
            return true;
        }
        return false;
    }
}
