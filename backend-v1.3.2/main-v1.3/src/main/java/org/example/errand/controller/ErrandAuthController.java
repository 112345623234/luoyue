package org.example.errand.controller;

import org.example.errand.auth.AccountAuthService;
import org.example.errand.auth.TokenStoreService;
import org.example.errand.auth.TokenUser;
import org.example.errand.common.ApiResult;
import org.example.errand.common.ErrorCode;
import org.example.errand.config.ErrandProperties;
import org.example.errand.dto.LoginRequest;
import org.example.errand.dto.RegisterRequest;
import org.example.errand.dto.ChangePasswordRequest;
import org.example.errand.entity.SysUserEntity;
import org.example.errand.vo.LoginTokenVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import org.example.errand.common.RequestContext;

@Validated
@RestController
@RequestMapping("/api/v1/auth")
public class ErrandAuthController {

    @Resource
    private TokenStoreService tokenStoreService;

    @Resource
    private AccountAuthService accountAuthService;

    @Resource
    private ErrandProperties errandProperties;

    @PostMapping("/register")
    public ApiResult<LoginTokenVO> register(@Valid @RequestBody RegisterRequest request) {
        SysUserEntity user = accountAuthService.register(request.getAccount(), request.getPassword(), request.getRole());
        TokenStoreService.TokenPair tokenPair = tokenStoreService.issueToken(user.getId(), user.getRole(), request.getTerminal());
        return ApiResult.success(LoginTokenVO.build(
                tokenPair.getToken(),
                tokenPair.getRefreshToken(),
                user.getId(),
                user.getRole(),
                request.getTerminal(),
                tokenPair.getTtlHours()
        ));
    }

    @PostMapping("/login")
    public ApiResult<LoginTokenVO> login(@Valid @RequestBody LoginRequest request) {
        SysUserEntity user = accountAuthService.login(request.getAccount(), request.getPassword());
        TokenStoreService.TokenPair tokenPair = tokenStoreService.issueToken(user.getId(), user.getRole(), request.getTerminal());
        return ApiResult.success(LoginTokenVO.build(
                tokenPair.getToken(),
                tokenPair.getRefreshToken(),
                user.getId(),
                user.getRole(),
                request.getTerminal(),
                tokenPair.getTtlHours()
        ));
    }

    /**
     * Token 刷新：使用 refresh_token 获取新的 token
     * 请求头：X-Refresh-Token: <refresh_token>
     */
    @PostMapping("/refresh")
    public ApiResult<LoginTokenVO> refresh(@RequestHeader(value = "X-Refresh-Token", required = true) String refreshToken) {
        TokenStoreService.TokenPair tokenPair = tokenStoreService.refreshToken(refreshToken);
        if (tokenPair == null) {
            return ApiResult.fail(ErrorCode.UNAUTHORIZED, "刷新令牌无效或已过期，请重新登录");
        }
        
        // 获取用户信息（从新 token 中解析出来）
        TokenUser tokenUser = tokenStoreService.parseToken(tokenPair.getToken());
        return ApiResult.success(LoginTokenVO.build(
                tokenPair.getToken(),
                tokenPair.getRefreshToken(),
                tokenUser.getUserId(),
                tokenUser.getRole(),
                tokenUser.getTerminal(),
                tokenPair.getTtlHours()
        ));
    }

    /**
     * 登出：撤销当前 token
     * 请求头：Authorization: Bearer <token>
     */
    @PostMapping("/logout")
    public ApiResult<Boolean> logout(@RequestHeader(value = "Authorization") String authorization) {
        // 提取 token（格式：Bearer <token>）
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ApiResult.fail(ErrorCode.UNAUTHORIZED, "授权令牌格式错误");
        }
        
        String token = authorization.substring(7); // 移除 "Bearer " 前缀
        
        // 验证 token 有效性
        TokenUser tokenUser = tokenStoreService.parseToken(token);
        if (tokenUser == null) {
            return ApiResult.fail(ErrorCode.UNAUTHORIZED, "授权令牌无效或已过期");
        }
        
        // 撤销 token
        tokenStoreService.revokeToken(token);
        
        return ApiResult.success(true);
    }

    /**
     * 修改密码：已登录用户调用
     */
    @PostMapping("/change-password")
    public ApiResult<Boolean> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        Long userId = RequestContext.getUserId();
        if (userId == null) {
            return ApiResult.fail(ErrorCode.UNAUTHORIZED, "用户未登录");
        }
        accountAuthService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
        return ApiResult.success(Boolean.TRUE);
    }
}
