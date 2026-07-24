package org.example.errand.auth;

import org.example.errand.common.RequestContext;
import org.example.errand.config.ErrandProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@Component("errandRequestContextFilter")
public class RequestContextFilter extends OncePerRequestFilter {

    @Resource
    private ErrandProperties errandProperties;

    @Resource
    private TokenStoreService tokenStoreService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requestIdHeader = errandProperties.getHeaders().getRequestId();
        String requestId = request.getHeader(requestIdHeader);
        if (requestId == null || requestId.trim().isEmpty()) {
            requestId = UUID.randomUUID().toString();
        }
        RequestContext.setRequestId(requestId);
        response.setHeader(requestIdHeader, requestId);

        // 尝试可选认证：如果提供了 token 则解析并设置用户上下文（不强制要求）
        String authHeader = request.getHeader(errandProperties.getHeaders().getAuthorization());
        if (authHeader != null && authHeader.startsWith(errandProperties.getHeaders().getAuthorizationPrefix())) {
            String token = authHeader.substring(errandProperties.getHeaders().getAuthorizationPrefix().length());
            TokenUser tokenUser = tokenStoreService.parseToken(token);
            if (tokenUser != null && tokenUser.getUserId() != null) {
                RequestContext.setUserId(tokenUser.getUserId());
                RequestContext.setRole(tokenUser.getRole());
                RequestContext.setTerminal(tokenUser.getTerminal());
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            RequestContext.clear();
        }
    }
}
