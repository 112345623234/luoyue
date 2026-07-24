package org.example.errand.auth;

import com.alibaba.fastjson2.JSON;
import org.example.errand.config.ErrandProperties;
import org.example.errand.entity.SysUserEntity;
import org.example.mapper.errand.SysUserMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class TokenStoreService {

    @Resource
    private RedisTemplate<String, Serializable> redisTemplate;

    @Resource
    private ErrandProperties errandProperties;

    @Resource
    private SysUserMapper sysUserMapper;

    /**
     * 签发 token 和 refresh_token
     */
    public TokenPair issueToken(Long userId, String role, String terminal) {
        String token = generateToken();
        String refreshToken = generateToken();
        
        TokenUser tokenUser = new TokenUser();
        tokenUser.setUserId(userId);
        tokenUser.setRole(role);
        tokenUser.setTerminal(terminal);
        
        // 存储 token
        String tokenKey = errandProperties.getToken().getRedisPrefix() + token;
        redisTemplate.opsForValue().set(
                tokenKey,
                JSON.toJSONString(tokenUser),
                errandProperties.getToken().getTtlHours(),
                TimeUnit.HOURS
        );
        
        // 存储 refresh_token（一次性使用，过期时间更长）
        String refreshTokenKey = errandProperties.getToken().getRefreshTokenPrefix() + refreshToken;
        redisTemplate.opsForValue().set(
                refreshTokenKey,
                JSON.toJSONString(tokenUser),
                errandProperties.getToken().getRefreshTokenTtlHours(),
                TimeUnit.HOURS
        );
        
        return new TokenPair(token, refreshToken, errandProperties.getToken().getTtlHours());
    }

    /**
     * 只签发 token（用于登录）
     */
    public String issueTokenOnly(Long userId, String role, String terminal) {
        String token = generateToken();
        TokenUser tokenUser = new TokenUser();
        tokenUser.setUserId(userId);
        tokenUser.setRole(role);
        tokenUser.setTerminal(terminal);
        redisTemplate.opsForValue().set(
                errandProperties.getToken().getRedisPrefix() + token,
                JSON.toJSONString(tokenUser),
                errandProperties.getToken().getTtlHours(),
                TimeUnit.HOURS
        );
        return token;
    }

    /**
     * 解析 token
     */
    public TokenUser parseToken(String token) {
        Object raw = redisTemplate.opsForValue().get(errandProperties.getToken().getRedisPrefix() + token);
        if (raw == null) {
            return null;
        }
        return JSON.parseObject(String.valueOf(raw), TokenUser.class);
    }

    /**
     * 使用 refresh_token 获取新的 token 对
     */
    public TokenPair refreshToken(String refreshToken) {
        String refreshTokenKey = errandProperties.getToken().getRefreshTokenPrefix() + refreshToken;
        Object raw = redisTemplate.opsForValue().get(refreshTokenKey);
        if (raw == null) {
            return null; // refresh_token 无效或已过期
        }
        
        TokenUser oldTokenUser = JSON.parseObject(String.valueOf(raw), TokenUser.class);

        // 删除旧的 refresh_token（一次性使用）
        redisTemplate.delete(refreshTokenKey);

        // 从数据库读取最新角色（审批通过后角色可能已变更）
        String currentRole = oldTokenUser.getRole();
        SysUserEntity user = sysUserMapper.selectById(oldTokenUser.getUserId());
        if (user != null) {
            currentRole = user.getRole();
        }

        // 签发新的 token 和 refresh_token（使用最新角色）
        return issueToken(oldTokenUser.getUserId(), currentRole, oldTokenUser.getTerminal());
    }

    /**
     * 撤销 token（登出）
     */
    public void revokeToken(String token) {
        String tokenKey = errandProperties.getToken().getRedisPrefix() + token;
        redisTemplate.delete(tokenKey);
    }

    /**
     * 生成随机 token
     */
    private String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Token 对：包含 access token 和 refresh token
     */
    public static class TokenPair {
        private String token;
        private String refreshToken;
        private int ttlHours;

        public TokenPair(String token, String refreshToken, int ttlHours) {
            this.token = token;
            this.refreshToken = refreshToken;
            this.ttlHours = ttlHours;
        }

        public String getToken() {
            return token;
        }

        public String getRefreshToken() {
            return refreshToken;
        }

        public int getTtlHours() {
            return ttlHours;
        }
    }
}
