package org.example.errand.vo;

import java.time.OffsetDateTime;

public class LoginTokenVO {
    private String token;
    private String tokenType;
    private String expiresAt;
    private String userId;
    private String role;
    private String terminal;
    private String refreshToken;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public static LoginTokenVO build(String token, Long userId, String role, String terminal, int ttlHours) {
        LoginTokenVO vo = new LoginTokenVO();
        vo.setToken(token);
        vo.setTokenType("Bearer");
        vo.setUserId(String.valueOf(userId));
        vo.setRole(role);
        vo.setTerminal(terminal);
        vo.setExpiresAt(OffsetDateTime.now().plusHours(ttlHours).toString());
        return vo;
    }

    public static LoginTokenVO build(String token, String refreshToken, Long userId, String role, String terminal, int ttlHours) {
        LoginTokenVO vo = build(token, userId, role, terminal, ttlHours);
        vo.setRefreshToken(refreshToken);
        return vo;
    }
}
