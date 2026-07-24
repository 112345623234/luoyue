package org.example.errand.service.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.errand.common.BizException;
import org.example.errand.common.ErrorCode;
import org.example.errand.entity.ErrandGrabRecordEntity;
import org.example.errand.entity.ErrandRunnerProfileEntity;
import org.example.errand.entity.ErrandTaskEntity;
import org.example.errand.entity.RunnerApplicationEntity;
import org.example.errand.entity.SysAuditLogEntity;
import org.example.errand.entity.SysUserEntity;
import org.example.errand.entity.TaskStatus;
import org.example.mapper.errand.ErrandGrabRecordMapper;
import org.example.mapper.errand.ErrandRunnerProfileMapper;
import org.example.mapper.errand.ErrandTaskMapper;
import org.example.mapper.errand.RunnerApplicationMapper;
import org.example.mapper.errand.SysAuditLogMapper;
import org.example.mapper.errand.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class AdminUserManagementService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private SysAuditLogMapper sysAuditLogMapper;

    @Resource
    private ErrandTaskMapper errandTaskMapper;

    @Resource
    private ErrandGrabRecordMapper errandGrabRecordMapper;

    @Resource
    private RunnerApplicationMapper runnerApplicationMapper;

    @Resource
    private ErrandRunnerProfileMapper errandRunnerProfileMapper;

    @Transactional(rollbackFor = Exception.class)
    public void demoteRunner(Long adminId, Long userId) {
        SysUserEntity user = sysUserMapper.selectById(userId);
        if (user == null || user.getIsDeleted() != null && user.getIsDeleted() == 1) {
            throw new BizException(ErrorCode.NOT_FOUND, "USER_NOT_FOUND");
        }
        if (!"RUNNER".equalsIgnoreCase(user.getRole())) {
            throw new BizException(ErrorCode.INVALID_PARAM, "TARGET_NOT_RUNNER");
        }

        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUserEntity>()
                .eq(SysUserEntity::getId, userId)
                .set(SysUserEntity::getRole, "STUDENT"));

        writeAudit(adminId, "DEMOTE_RUNNER", "SYS_USER", userId, "role=RUNNER->STUDENT");
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long adminId, Long userId) {
        SysUserEntity user = sysUserMapper.selectById(userId);
        if (user == null || user.getIsDeleted() != null && user.getIsDeleted() == 1) {
            throw new BizException(ErrorCode.NOT_FOUND, "USER_NOT_FOUND");
        }
        if ("ADMIN".equalsIgnoreCase(user.getRole()) || "SUPER_ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BizException(ErrorCode.FORBIDDEN, "CANNOT_DELETE_ADMIN");
        }

        // 1. 该用户发布的任务 → 软删除
        errandTaskMapper.update(null, new LambdaUpdateWrapper<ErrandTaskEntity>()
                .eq(ErrandTaskEntity::getPublisherId, userId)
                .set(ErrandTaskEntity::getIsDeleted, 1));

        // 2. 该用户作为接单人的任务 → 释放（重置为可抢状态）
        errandTaskMapper.update(null, new LambdaUpdateWrapper<ErrandTaskEntity>()
                .eq(ErrandTaskEntity::getAssignedRunnerId, userId)
                .set(ErrandTaskEntity::getAssignedRunnerId, null)
                .set(ErrandTaskEntity::getStatus, TaskStatus.REPUBLISHED)
                .set(ErrandTaskEntity::getGrabbedAt, null));

        // 3. 抢单记录 → 软删除
        errandGrabRecordMapper.update(null, new LambdaUpdateWrapper<ErrandGrabRecordEntity>()
                .eq(ErrandGrabRecordEntity::getRunnerId, userId)
                .set(ErrandGrabRecordEntity::getIsDeleted, 1));

        // 4. 跑手申请 → 软删除
        runnerApplicationMapper.update(null, new LambdaUpdateWrapper<RunnerApplicationEntity>()
                .eq(RunnerApplicationEntity::getUserId, userId)
                .set(RunnerApplicationEntity::getIsDeleted, 1));

        // 5. 跑手画像 → 删除（该表无逻辑删除字段）
        errandRunnerProfileMapper.delete(new LambdaQueryWrapper<ErrandRunnerProfileEntity>()
                .eq(ErrandRunnerProfileEntity::getRunnerId, userId));

        // 6. 用户本身 → 软删除 + 禁用
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUserEntity>()
                .eq(SysUserEntity::getId, userId)
                .set(SysUserEntity::getIsDeleted, 1)
                .set(SysUserEntity::getStatus, 0));

        writeAudit(adminId, "DELETE_USER", "SYS_USER", userId, "account=" + user.getAccount() + " role=" + user.getRole());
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
