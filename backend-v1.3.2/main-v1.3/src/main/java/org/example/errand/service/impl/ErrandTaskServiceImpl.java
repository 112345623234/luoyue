package org.example.errand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.errand.common.BizException;
import org.example.errand.common.ErrorCode;
import org.example.errand.common.PageData;
import org.example.errand.config.ErrandProperties;
import org.example.errand.dto.CreateTaskRequest;
import org.example.errand.dto.MyOrderQuery;
import org.example.errand.dto.OpenTaskQuery;
import org.example.errand.dto.UpdateRunnerProfileRequest;
import org.example.errand.dto.UpdateTaskRequest;
import org.example.errand.entity.ErrandGrabRecordEntity;
import org.example.errand.entity.ErrandRunnerProfileEntity;
import org.example.errand.entity.ErrandTaskEntity;
import org.example.errand.entity.SysUserEntity;
import org.example.errand.entity.TaskStatus;
import org.example.errand.mq.ErrandTimeoutProducer;
import org.example.errand.mq.TaskTimeoutPayload;
import org.example.errand.service.ErrandTaskService;
import org.example.errand.service.support.RunnerProfileDomainService;
import org.example.errand.service.support.RunnerApplicationDomainService;
import org.example.errand.service.support.TaskMatchScoreCalculator;
import org.example.errand.service.support.TaskViewAssembler;
import org.example.errand.vo.MyOrderVO;
import org.example.errand.vo.TaskVO;
import org.example.mapper.errand.ErrandGrabRecordMapper;
import org.example.mapper.errand.ErrandTaskMapper;
import org.example.mapper.errand.SysUserMapper;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
public class ErrandTaskServiceImpl implements ErrandTaskService {

    @Resource
    private ErrandTaskMapper errandTaskMapper;

    @Resource
    private ErrandGrabRecordMapper errandGrabRecordMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private RunnerProfileDomainService runnerProfileDomainService;

    @Resource
    private RunnerApplicationDomainService runnerApplicationDomainService;

    @Resource
    private TaskMatchScoreCalculator taskMatchScoreCalculator;

    @Resource
    private TaskViewAssembler taskViewAssembler;

    @Resource
    private ErrandTimeoutProducer errandTimeoutProducer;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private ErrandProperties errandProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO createTask(CreateTaskRequest request, Long publisherId) {
        ErrandTaskEntity task = new ErrandTaskEntity();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPickupAddress(request.getPickupAddress());
        task.setDeliveryAddress(request.getDeliveryAddress());
        task.setPickupLatitude(request.getPickupLatitude());
        task.setPickupLongitude(request.getPickupLongitude());
        task.setDeliveryLatitude(request.getDeliveryLatitude());
        task.setDeliveryLongitude(request.getDeliveryLongitude());
        task.setRewardAmountFen(request.getRewardAmountFen());
        task.setPublisherId(publisherId);
        task.setStatus(TaskStatus.NEW);
        task.setAcceptTimeoutMinutes(request.getAcceptTimeoutMinutes());
        task.setExpectFinishAt(request.getExpectFinishAt());
        task.setRepublishCount(0);
        errandTaskMapper.insert(task);
        return taskViewAssembler.toTaskVO(task, null);
    }

    @Override
    public PageData<TaskVO> listOpenTasks(OpenTaskQuery query, Long runnerId) {
        int pageNo = query.getPageNo() == null || query.getPageNo() < 1 ? 1 : query.getPageNo();
        int defaultPageSize = errandProperties.getTask().getListDefaultPageSize();
        int maxPageSize = errandProperties.getTask().getListMaxPageSize();
        int pageSize = query.getPageSize() == null
                ? defaultPageSize
                : Math.min(maxPageSize, Math.max(1, query.getPageSize()));

        LambdaQueryWrapper<ErrandTaskEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ErrandTaskEntity::getStatus, TaskStatus.NEW, TaskStatus.REPUBLISHED)
                .orderByDesc(ErrandTaskEntity::getGmtCreate);

        // 关键词模糊搜索（标题）
        if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
            wrapper.like(ErrandTaskEntity::getTitle, query.getKeyword().trim());
        }

        // 排除当前用户自己发布的任务
        if (query.getExcludePublisherId() != null) {
            wrapper.ne(ErrandTaskEntity::getPublisherId, query.getExcludePublisherId());
        }

        Page<ErrandTaskEntity> page = new Page<>(pageNo, pageSize);
        Page<ErrandTaskEntity> resultPage = errandTaskMapper.selectPage(page, wrapper);

        ErrandRunnerProfileEntity profile = runnerProfileDomainService.findByRunnerId(runnerId);
        BigDecimal runnerLat = runnerProfileDomainService.resolveRunnerLatitude(query.getRunnerLatitude(), profile);
        BigDecimal runnerLng = runnerProfileDomainService.resolveRunnerLongitude(query.getRunnerLongitude(), profile);
        int reputation = runnerProfileDomainService.resolveReputationScore(profile);

        List<TaskVO> list = new ArrayList<>();
        for (ErrandTaskEntity entity : resultPage.getRecords()) {
            double score = taskMatchScoreCalculator.calcMatchScore(runnerLat, runnerLng, entity, reputation);
            list.add(taskViewAssembler.toTaskVO(entity, score));
        }

        list.sort(Comparator.comparing(TaskVO::getMatchScore, Comparator.nullsLast(Comparator.reverseOrder())));
        return new PageData<>(pageNo, pageSize, resultPage.getTotal(), list);
    }

    @Override
    public TaskVO getTaskDetail(Long taskId) {
        ErrandTaskEntity task = errandTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "TASK_NOT_FOUND");
        }
        return taskViewAssembler.toTaskVO(task, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO grabTask(Long taskId, Long runnerId) {
        runnerApplicationDomainService.ensureRunnerApproved(runnerId);
        RLock lock = redissonClient.getLock(errandProperties.getLock().getGrabKeyPrefix() + taskId);
        try {
            boolean locked = lock.tryLock(
                    errandProperties.getLock().getWaitSeconds(),
                    errandProperties.getLock().getLeaseSeconds(),
                    TimeUnit.SECONDS
            );
            if (!locked) {
                throw new BizException(ErrorCode.LOCK_FAILED, "TASK_GRAB_LOCK_FAILED");
            }

            ErrandTaskEntity task = errandTaskMapper.selectById(taskId);
            if (task == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "TASK_NOT_FOUND");
            }
            if (!Objects.equals(task.getStatus(), TaskStatus.NEW) && !Objects.equals(task.getStatus(), TaskStatus.REPUBLISHED)) {
                throw new BizException(ErrorCode.TASK_NOT_OPEN, "TASK_NOT_OPEN");
            }
            if (task.getPublisherId() != null && task.getPublisherId().equals(runnerId)) {
                throw new BizException(ErrorCode.FORBIDDEN, "PUBLISHER_CAN_NOT_GRAB_SELF_TASK");
            }

            LambdaUpdateWrapper<ErrandTaskEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ErrandTaskEntity::getTaskId, taskId)
                    .in(ErrandTaskEntity::getStatus, TaskStatus.NEW, TaskStatus.REPUBLISHED)
                    .set(ErrandTaskEntity::getAssignedRunnerId, runnerId)
                    .set(ErrandTaskEntity::getStatus, TaskStatus.ASSIGNED)
                    .set(ErrandTaskEntity::getGrabbedAt, LocalDateTime.now());

            int updated = errandTaskMapper.update(null, updateWrapper);
            if (updated == 0) {
                throw new BizException(ErrorCode.TASK_ALREADY_GRABBED, "TASK_ALREADY_GRABBED");
            }

            ErrandGrabRecordEntity record = new ErrandGrabRecordEntity();
            record.setTaskId(taskId);
            record.setRunnerId(runnerId);
            record.setStatus(TaskStatus.ASSIGNED);
            record.setGrabAt(LocalDateTime.now());
            record.setTimeoutAt(LocalDateTime.now().plusMinutes(task.getAcceptTimeoutMinutes()));
            errandGrabRecordMapper.insert(record);

            TaskTimeoutPayload payload = new TaskTimeoutPayload();
            payload.setTaskId(taskId);
            payload.setGrabRecordId(record.getRecordId());
            errandTimeoutProducer.sendTimeoutEvent(payload, task.getAcceptTimeoutMinutes());

            task.setAssignedRunnerId(runnerId);
            task.setStatus(TaskStatus.ASSIGNED);
            task.setGrabbedAt(LocalDateTime.now());
            return taskViewAssembler.toTaskVO(task, null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException(ErrorCode.INTERNAL_ERROR, "GRAB_INTERRUPTED");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO completeTask(Long taskId, Long runnerId) {
        ErrandTaskEntity task = errandTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "TASK_NOT_FOUND");
        }
        if (!Objects.equals(task.getStatus(), TaskStatus.ASSIGNED) || !Objects.equals(task.getAssignedRunnerId(), runnerId)) {
            throw new BizException(ErrorCode.FORBIDDEN, "TASK_NOT_OWNED_BY_RUNNER");
        }

        LambdaUpdateWrapper<ErrandTaskEntity> updateTask = new LambdaUpdateWrapper<>();
        updateTask.eq(ErrandTaskEntity::getTaskId, taskId)
                .eq(ErrandTaskEntity::getAssignedRunnerId, runnerId)
                .eq(ErrandTaskEntity::getStatus, TaskStatus.ASSIGNED)
                .set(ErrandTaskEntity::getStatus, TaskStatus.COMPLETED);
        errandTaskMapper.update(null, updateTask);

        LambdaUpdateWrapper<ErrandGrabRecordEntity> updateRecord = new LambdaUpdateWrapper<>();
        updateRecord.eq(ErrandGrabRecordEntity::getTaskId, taskId)
                .eq(ErrandGrabRecordEntity::getRunnerId, runnerId)
                .eq(ErrandGrabRecordEntity::getStatus, TaskStatus.ASSIGNED)
                .set(ErrandGrabRecordEntity::getStatus, TaskStatus.COMPLETED)
                .set(ErrandGrabRecordEntity::getCompleteAt, LocalDateTime.now());
        errandGrabRecordMapper.update(null, updateRecord);

        task.setStatus(TaskStatus.COMPLETED);
        return taskViewAssembler.toTaskVO(task, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO updateTask(Long taskId, UpdateTaskRequest request, Long userId, String role) {
        ErrandTaskEntity task = errandTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "TASK_NOT_FOUND");
        }

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role) || "SUPER_ADMIN".equalsIgnoreCase(role);
        boolean isOwner = task.getPublisherId() != null && task.getPublisherId().equals(userId);

        if (!isAdmin && !isOwner) {
            throw new BizException(ErrorCode.FORBIDDEN, "TASK_NOT_OWNED");
        }

        if (!TaskStatus.NEW.equals(task.getStatus()) && !TaskStatus.REPUBLISHED.equals(task.getStatus())) {
            throw new BizException(ErrorCode.TASK_NOT_OPEN, "TASK_CANNOT_EDIT_COMPLETED_OR_ASSIGNED");
        }

        LambdaUpdateWrapper<ErrandTaskEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ErrandTaskEntity::getTaskId, taskId);

        if (request.getTitle() != null) wrapper.set(ErrandTaskEntity::getTitle, request.getTitle());
        if (request.getDescription() != null) wrapper.set(ErrandTaskEntity::getDescription, request.getDescription());
        if (request.getPickupAddress() != null) wrapper.set(ErrandTaskEntity::getPickupAddress, request.getPickupAddress());
        if (request.getDeliveryAddress() != null) wrapper.set(ErrandTaskEntity::getDeliveryAddress, request.getDeliveryAddress());
        if (request.getPickupLatitude() != null) wrapper.set(ErrandTaskEntity::getPickupLatitude, request.getPickupLatitude());
        if (request.getPickupLongitude() != null) wrapper.set(ErrandTaskEntity::getPickupLongitude, request.getPickupLongitude());
        if (request.getDeliveryLatitude() != null) wrapper.set(ErrandTaskEntity::getDeliveryLatitude, request.getDeliveryLatitude());
        if (request.getDeliveryLongitude() != null) wrapper.set(ErrandTaskEntity::getDeliveryLongitude, request.getDeliveryLongitude());
        if (request.getRewardAmountFen() != null) wrapper.set(ErrandTaskEntity::getRewardAmountFen, request.getRewardAmountFen());
        if (request.getAcceptTimeoutMinutes() != null) wrapper.set(ErrandTaskEntity::getAcceptTimeoutMinutes, request.getAcceptTimeoutMinutes());
        if (request.getExpectFinishAt() != null) wrapper.set(ErrandTaskEntity::getExpectFinishAt, request.getExpectFinishAt());

        errandTaskMapper.update(null, wrapper);
        ErrandTaskEntity updated = errandTaskMapper.selectById(taskId);
        return taskViewAssembler.toTaskVO(updated, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRunnerProfile(Long runnerId, UpdateRunnerProfileRequest request) {
        runnerProfileDomainService.upsertProfile(runnerId, request);
    }

    @Override
    public PageData<MyOrderVO> queryMyOrders(MyOrderQuery query, Long userId, String role) {
        int pageNo = query.getPageNo() == null || query.getPageNo() < 1 ? 1 : query.getPageNo();
        int pageSize = query.getPageSize() == null ? 5 : Math.max(1, Math.min(100, query.getPageSize()));

        LambdaQueryWrapper<ErrandTaskEntity> wrapper = new LambdaQueryWrapper<>();

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role) || "SUPER_ADMIN".equalsIgnoreCase(role);
        String filter = query.getFilter();

        // status filter values
        if ("OPEN".equalsIgnoreCase(filter)) {
            wrapper.in(ErrandTaskEntity::getStatus, TaskStatus.NEW, TaskStatus.REPUBLISHED);
        } else if ("COMPLETED".equalsIgnoreCase(filter)) {
            wrapper.eq(ErrandTaskEntity::getStatus, TaskStatus.COMPLETED);
        } else if ("CANCELLED".equalsIgnoreCase(filter)) {
            wrapper.eq(ErrandTaskEntity::getStatus, TaskStatus.CANCELLED);
        } else if ("published".equalsIgnoreCase(filter)) {
            wrapper.eq(ErrandTaskEntity::getPublisherId, userId);
        } else if ("grabbed".equalsIgnoreCase(filter)) {
            wrapper.eq(ErrandTaskEntity::getAssignedRunnerId, userId);
        } else if (isAdmin) {
            // admin with no filter → all orders, no user scope
        } else {
            wrapper.and(w -> w.eq(ErrandTaskEntity::getPublisherId, userId)
                            .or().eq(ErrandTaskEntity::getAssignedRunnerId, userId));
        }

        if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
            wrapper.like(ErrandTaskEntity::getTitle, query.getKeyword().trim());
        }

        wrapper.orderByDesc(ErrandTaskEntity::getGmtCreate);
        Page<ErrandTaskEntity> page = new Page<>(pageNo, pageSize);
        Page<ErrandTaskEntity> result = errandTaskMapper.selectPage(page, wrapper);

        List<MyOrderVO> records = new ArrayList<>();
        for (ErrandTaskEntity entity : result.getRecords()) {
            MyOrderVO vo = new MyOrderVO();
            vo.setTaskId(String.valueOf(entity.getTaskId()));
            vo.setTitle(entity.getTitle());
            vo.setDescription(entity.getDescription());
            vo.setPickupAddress(entity.getPickupAddress());
            vo.setDeliveryAddress(entity.getDeliveryAddress());
            vo.setRewardAmountFen(entity.getRewardAmountFen());
            vo.setStatus(entity.getStatus());
            vo.setPublisherAccount(resolveAccount(entity.getPublisherId()));
            vo.setRunnerAccount(resolveAccount(entity.getAssignedRunnerId()));
            vo.setCreatedAt(entity.getGmtCreate() == null ? null : entity.getGmtCreate().toString());
            vo.setGrabbedAt(entity.getGrabbedAt() == null ? null : entity.getGrabbedAt().toString());
            vo.setExpectFinishAt(entity.getExpectFinishAt() == null ? null : entity.getExpectFinishAt().toString());
            records.add(vo);
        }
        return new PageData<>(pageNo, pageSize, result.getTotal(), records);
    }

    private String resolveAccount(Long userId) {
        if (userId == null) return null;
        SysUserEntity user = sysUserMapper.selectById(userId);
        return user == null ? null : user.getAccount();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleTaskTimeout(Long taskId, Long grabRecordId) {
        ErrandGrabRecordEntity record = errandGrabRecordMapper.selectById(grabRecordId);
        if (record == null || !Objects.equals(record.getTaskId(), taskId)) {
            return;
        }
        if (!Objects.equals(record.getStatus(), TaskStatus.ASSIGNED)) {
            return;
        }

        ErrandTaskEntity task = errandTaskMapper.selectById(taskId);
        if (task == null || !Objects.equals(task.getStatus(), TaskStatus.ASSIGNED)) {
            return;
        }

        // MQ 已通过 TTL 保证了时序，此处不再提前返回
        LambdaUpdateWrapper<ErrandTaskEntity> updateTask = new LambdaUpdateWrapper<>();
        updateTask.eq(ErrandTaskEntity::getTaskId, taskId)
                .eq(ErrandTaskEntity::getStatus, TaskStatus.ASSIGNED)
                .set(ErrandTaskEntity::getStatus, TaskStatus.REPUBLISHED)
                .set(ErrandTaskEntity::getAssignedRunnerId, null)
                .set(ErrandTaskEntity::getRepublishCount, task.getRepublishCount() == null ? 1 : task.getRepublishCount() + 1);
        errandTaskMapper.update(null, updateTask);

        LambdaUpdateWrapper<ErrandGrabRecordEntity> updateRecord = new LambdaUpdateWrapper<>();
        updateRecord.eq(ErrandGrabRecordEntity::getRecordId, grabRecordId)
                .eq(ErrandGrabRecordEntity::getStatus, TaskStatus.ASSIGNED)
            .set(ErrandGrabRecordEntity::getStatus, TaskStatus.TIMEOUT)
                .set(ErrandGrabRecordEntity::getFailReason, "AUTO_REPUBLISH");
        errandGrabRecordMapper.update(null, updateRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO cancelTask(Long taskId, Long userId, String role) {
        ErrandTaskEntity task = errandTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "TASK_NOT_FOUND");
        }

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role) || "SUPER_ADMIN".equalsIgnoreCase(role);
        boolean isOwner = task.getPublisherId() != null && task.getPublisherId().equals(userId);
        if (!isAdmin && !isOwner) {
            throw new BizException(ErrorCode.FORBIDDEN, "NOT_TASK_OWNER");
        }

        if (TaskStatus.CANCELLED.equals(task.getStatus())) {
            throw new BizException(ErrorCode.TASK_NOT_OPEN, "TASK_ALREADY_CANCELLED");
        }

        task.setStatus(TaskStatus.CANCELLED);
        errandTaskMapper.updateById(task);

        return taskViewAssembler.toTaskVO(task, null);
    }

}
