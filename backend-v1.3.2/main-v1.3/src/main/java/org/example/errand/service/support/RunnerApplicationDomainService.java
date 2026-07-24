package org.example.errand.service.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.errand.common.BizException;
import org.example.errand.common.ErrorCode;
import org.example.errand.entity.RunnerApplicationEntity;
import org.example.errand.entity.SysUserEntity;
import org.example.mapper.errand.RunnerApplicationMapper;
import org.example.mapper.errand.SysUserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RunnerApplicationDomainService {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    @Resource
    private RunnerApplicationMapper runnerApplicationMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    public RunnerApplicationEntity submit(Long userId, String applyReason) {
        RunnerApplicationEntity latest = findLatestByUserId(userId);
        if (latest != null && STATUS_PENDING.equals(latest.getApplyStatus())) {
            throw new BizException(ErrorCode.RUNNER_APPLY_PENDING, "RUNNER_APPLY_PENDING");
        }
        if (latest != null && STATUS_APPROVED.equals(latest.getApplyStatus())) {
            throw new BizException(ErrorCode.RUNNER_ALREADY_APPROVED, "RUNNER_ALREADY_APPROVED");
        }

        RunnerApplicationEntity entity = new RunnerApplicationEntity();
        entity.setUserId(userId);
        entity.setApplyStatus(STATUS_PENDING);
        entity.setApplyReason(applyReason);
        entity.setIsDeleted(0);
        runnerApplicationMapper.insert(entity);
        return entity;
    }

    public RunnerApplicationEntity findById(Long id) {
        return runnerApplicationMapper.selectById(id);
    }

    public RunnerApplicationEntity findLatestByUserId(Long userId) {
        return runnerApplicationMapper.selectOne(new LambdaQueryWrapper<RunnerApplicationEntity>()
                .eq(RunnerApplicationEntity::getUserId, userId)
                .orderByDesc(RunnerApplicationEntity::getId)
                .last("limit 1"));
    }

    public List<RunnerApplicationEntity> listPending(int limit) {
        return listPending(limit, null);
    }

    public List<RunnerApplicationEntity> listPending(int limit, String keyword) {
        LambdaQueryWrapper<RunnerApplicationEntity> wrapper = new LambdaQueryWrapper<RunnerApplicationEntity>()
                .eq(RunnerApplicationEntity::getApplyStatus, STATUS_PENDING)
                .orderByAsc(RunnerApplicationEntity::getId);

        if (keyword != null && !keyword.trim().isEmpty()) {
            List<SysUserEntity> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUserEntity>()
                    .like(SysUserEntity::getAccount, keyword.trim())
                    .select(SysUserEntity::getId));
            List<Long> userIds = users.stream().map(SysUserEntity::getId).collect(java.util.stream.Collectors.toList());
            if (userIds.isEmpty()) {
                return java.util.Collections.emptyList();
            }
            wrapper.in(RunnerApplicationEntity::getUserId, userIds);
        }

        return runnerApplicationMapper.selectList(wrapper.last("limit " + limit));
    }

    public void approve(Long applicationId, Long reviewerId, String reason) {
        RunnerApplicationEntity application = runnerApplicationMapper.selectById(applicationId);
        if (application == null || !STATUS_PENDING.equals(application.getApplyStatus())) {
            throw new BizException(ErrorCode.INVALID_PARAM, "APPLICATION_NOT_PENDING");
        }

        int affected = runnerApplicationMapper.update(null, new LambdaUpdateWrapper<RunnerApplicationEntity>()
                .eq(RunnerApplicationEntity::getId, applicationId)
                .eq(RunnerApplicationEntity::getApplyStatus, STATUS_PENDING)
                .set(RunnerApplicationEntity::getApplyStatus, STATUS_APPROVED)
                .set(RunnerApplicationEntity::getReviewerId, reviewerId)
                .set(RunnerApplicationEntity::getReviewTime, LocalDateTime.now())
                .set(RunnerApplicationEntity::getReviewReason, reason));
        if (affected == 0) {
            throw new BizException(ErrorCode.INVALID_PARAM, "APPLICATION_NOT_PENDING");
        }

        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUserEntity>()
                .eq(SysUserEntity::getId, application.getUserId())
                .set(SysUserEntity::getRole, "RUNNER"));
    }

    public void reject(Long applicationId, Long reviewerId, String reason) {
        int affected = runnerApplicationMapper.update(null, new LambdaUpdateWrapper<RunnerApplicationEntity>()
                .eq(RunnerApplicationEntity::getId, applicationId)
                .eq(RunnerApplicationEntity::getApplyStatus, STATUS_PENDING)
                .set(RunnerApplicationEntity::getApplyStatus, STATUS_REJECTED)
                .set(RunnerApplicationEntity::getReviewerId, reviewerId)
                .set(RunnerApplicationEntity::getReviewTime, LocalDateTime.now())
                .set(RunnerApplicationEntity::getReviewReason, reason));
        if (affected == 0) {
            throw new BizException(ErrorCode.INVALID_PARAM, "APPLICATION_NOT_PENDING");
        }
    }

    public void ensureRunnerApproved(Long userId) {
        RunnerApplicationEntity latest = findLatestByUserId(userId);
        if (latest == null || !STATUS_APPROVED.equals(latest.getApplyStatus())) {
            throw new BizException(ErrorCode.RUNNER_NOT_APPROVED, "RUNNER_NOT_APPROVED");
        }
    }
}
