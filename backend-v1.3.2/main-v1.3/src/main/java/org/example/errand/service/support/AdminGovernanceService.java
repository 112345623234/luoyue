package org.example.errand.service.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.errand.auth.AccountAuthService;
import org.example.errand.common.BizException;
import org.example.errand.common.ErrorCode;
import org.example.errand.entity.SysAdminRelationEntity;
import org.example.errand.entity.SysAuditLogEntity;
import org.example.errand.entity.SysUserEntity;
import org.example.mapper.errand.SysAdminRelationMapper;
import org.example.mapper.errand.SysAuditLogMapper;
import org.example.mapper.errand.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class AdminGovernanceService {

    private static final String RELATION_ACTIVE = "ACTIVE";
    private static final String RELATION_DISABLED = "DISABLED";

    @Resource
    private AccountAuthService accountAuthService;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private SysAdminRelationMapper sysAdminRelationMapper;

    @Resource
    private SysAuditLogMapper sysAuditLogMapper;

    @Transactional(rollbackFor = Exception.class)
    public SysUserEntity createAdmin(Long superAdminId, String account, String password) {
        SysUserEntity admin = accountAuthService.createAdminAccount(account, password);

        SysAdminRelationEntity relation = new SysAdminRelationEntity();
        relation.setSuperAdminId(superAdminId);
        relation.setAdminId(admin.getId());
        relation.setStatus(RELATION_ACTIVE);
        relation.setIsDeleted(0);
        sysAdminRelationMapper.insert(relation);

        writeAudit(superAdminId, "CREATE_ADMIN", "SYS_USER", admin.getId(), "account=" + account);
        return admin;
    }

    @Transactional(rollbackFor = Exception.class)
    public void disableAdmin(Long superAdminId, Long adminId) {
        SysUserEntity admin = sysUserMapper.selectById(adminId);
        if (admin == null || admin.getIsDeleted() != null && admin.getIsDeleted() == 1) {
            throw new BizException(ErrorCode.ADMIN_NOT_FOUND, "ADMIN_NOT_FOUND");
        }
        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new BizException(ErrorCode.INVALID_PARAM, "TARGET_NOT_ADMIN");
        }

        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUserEntity>()
                .eq(SysUserEntity::getId, adminId)
                .set(SysUserEntity::getStatus, 0));

        sysAdminRelationMapper.update(null, new LambdaUpdateWrapper<SysAdminRelationEntity>()
                .eq(SysAdminRelationEntity::getSuperAdminId, superAdminId)
                .eq(SysAdminRelationEntity::getAdminId, adminId)
                .set(SysAdminRelationEntity::getStatus, RELATION_DISABLED));

        writeAudit(superAdminId, "DISABLE_ADMIN", "SYS_USER", adminId, "status=0");
    }

    public void ensureSuperAdminExists(Long userId) {
        SysUserEntity user = sysUserMapper.selectById(userId);
        if (user == null || !"SUPER_ADMIN".equalsIgnoreCase(user.getRole()) || user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ErrorCode.FORBIDDEN, "FORBIDDEN_SUPER_ADMIN_ACCESS");
        }
    }

    public SysAdminRelationEntity findActiveRelation(Long superAdminId, Long adminId) {
        return sysAdminRelationMapper.selectOne(new LambdaQueryWrapper<SysAdminRelationEntity>()
                .eq(SysAdminRelationEntity::getSuperAdminId, superAdminId)
                .eq(SysAdminRelationEntity::getAdminId, adminId)
                .eq(SysAdminRelationEntity::getStatus, RELATION_ACTIVE)
                .last("limit 1"));
    }

    private void writeAudit(Long actorId, String action, String targetType, Long targetId, String detail) {
        SysAuditLogEntity audit = new SysAuditLogEntity();
        audit.setActorId(actorId);
        audit.setAction(action);
        audit.setTargetType(targetType);
        audit.setTargetId(targetId);
        audit.setDetail(detail);
        sysAuditLogMapper.insert(audit);
    }
}
