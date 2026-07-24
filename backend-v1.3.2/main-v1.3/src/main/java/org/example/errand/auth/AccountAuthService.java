package org.example.errand.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.errand.common.BizException;
import org.example.errand.common.ErrorCode;
import org.example.errand.config.ErrandProperties;
import org.example.errand.entity.SysUserEntity;
import org.example.mapper.errand.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AccountAuthService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private ErrandProperties errandProperties;

    private BCryptPasswordEncoder buildEncoder() {
        return new BCryptPasswordEncoder(errandProperties.getAuth().getPasswordPolicy().getBcryptStrength());
    }

    public SysUserEntity register(String account, String password, String role) {
        validatePassword(password);
        validateRole(role);
        SysUserEntity exists = findByAccount(account);
        if (exists != null) {
            throw new BizException(ErrorCode.ACCOUNT_ALREADY_EXISTS, "ACCOUNT_ALREADY_EXISTS");
        }
        SysUserEntity user = new SysUserEntity();
        user.setAccount(account);
        user.setPasswordHash(buildEncoder().encode(password));
        user.setRole(role.toUpperCase());
        user.setStatus(1);
        user.setIsDeleted(0);
        sysUserMapper.insert(user);
        return user;
    }

    public SysUserEntity createAdminAccount(String account, String password) {
        validatePassword(password);
        SysUserEntity exists = findByAccount(account);
        if (exists != null) {
            throw new BizException(ErrorCode.ADMIN_ALREADY_EXISTS, "ADMIN_ALREADY_EXISTS");
        }
        SysUserEntity user = new SysUserEntity();
        user.setAccount(account);
        user.setPasswordHash(buildEncoder().encode(password));
        user.setRole("ADMIN");
        user.setStatus(1);
        user.setIsDeleted(0);
        sysUserMapper.insert(user);
        return user;
    }

    public SysUserEntity login(String account, String password) {
        SysUserEntity user = findByAccount(account);
        if (user == null || user.getPasswordHash() == null) {
            throw new BizException(ErrorCode.INVALID_CREDENTIALS, "INVALID_CREDENTIALS");
        }
        if (!buildEncoder().matches(password, user.getPasswordHash())) {
            throw new BizException(ErrorCode.INVALID_CREDENTIALS, "INVALID_CREDENTIALS");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED, "ACCOUNT_DISABLED");
        }
        return user;
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "USER_NOT_AUTHENTICATED");
        }
        SysUserEntity user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "USER_NOT_FOUND");
        }
        if (user.getPasswordHash() == null || !buildEncoder().matches(oldPassword, user.getPasswordHash())) {
            throw new BizException(ErrorCode.INVALID_CREDENTIALS, "OLD_PASSWORD_INCORRECT");
        }
        validatePassword(newPassword);
        user.setPasswordHash(buildEncoder().encode(newPassword));
        sysUserMapper.updateById(user);
    }

    private SysUserEntity findByAccount(String account) {
        return sysUserMapper.selectOne(new LambdaQueryWrapper<SysUserEntity>()
                .eq(SysUserEntity::getAccount, account)
                .last("limit 1"));
    }

    private void validateRole(String role) {
        String upper = role == null ? "" : role.toUpperCase();
        if (!"STUDENT".equals(upper) && !"RUNNER".equals(upper)) {
            throw new BizException(ErrorCode.INVALID_PARAM, "role must be STUDENT or RUNNER");
        }
    }

    private void validatePassword(String password) {
        ErrandProperties.PasswordPolicy policy = errandProperties.getAuth().getPasswordPolicy();
        if (password == null || password.length() < policy.getMinLength()) {
            throw new BizException(ErrorCode.INVALID_PARAM, "password length not enough");
        }
        if (policy.getRequireUppercase() && password.equals(password.toLowerCase())) {
            throw new BizException(ErrorCode.INVALID_PARAM, "password requires uppercase letter");
        }
        if (policy.getRequireDigit() && !password.matches(".*\\d.*")) {
            throw new BizException(ErrorCode.INVALID_PARAM, "password requires digit");
        }
    }
}
