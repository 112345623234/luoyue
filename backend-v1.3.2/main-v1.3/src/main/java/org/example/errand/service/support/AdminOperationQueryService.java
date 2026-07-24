package org.example.errand.service.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.errand.common.PageData;
import org.example.errand.dto.AdminOrderQuery;
import org.example.errand.dto.AdminUserQuery;
import org.example.errand.entity.ErrandTaskEntity;
import org.example.errand.entity.SysUserEntity;
import org.example.errand.config.ErrandProperties;
import org.example.errand.vo.AdminOrderVO;
import org.example.errand.vo.AdminUserVO;
import org.example.mapper.errand.ErrandTaskMapper;
import org.example.mapper.errand.SysUserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminOperationQueryService {

    @Resource
    private ErrandTaskMapper errandTaskMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private ErrandProperties errandProperties;

    public PageData<AdminOrderVO> queryOrders(AdminOrderQuery query) {
        int pageNo = query.getPageNo() == null || query.getPageNo() < 1 ? 1 : query.getPageNo();
        int pageSize = query.getPageSize() == null ? 20 : Math.max(1, Math.min(100, query.getPageSize()));

        LambdaQueryWrapper<ErrandTaskEntity> wrapper = new LambdaQueryWrapper<>();
        if (query.getStatus() != null && !query.getStatus().trim().isEmpty()) {
            wrapper.eq(ErrandTaskEntity::getStatus, query.getStatus().trim().toUpperCase());
        }

        if (query.getPublisherAccount() != null && !query.getPublisherAccount().trim().isEmpty()) {
            List<Long> publisherIds = findUserIdsByAccountLike(query.getPublisherAccount().trim());
            if (publisherIds.isEmpty()) {
                return new PageData<>(pageNo, pageSize, 0L, Collections.emptyList());
            }
            wrapper.in(ErrandTaskEntity::getPublisherId, publisherIds);
        }

        if (query.getRunnerAccount() != null && !query.getRunnerAccount().trim().isEmpty()) {
            List<Long> runnerIds = findUserIdsByAccountLike(query.getRunnerAccount().trim());
            if (runnerIds.isEmpty()) {
                return new PageData<>(pageNo, pageSize, 0L, Collections.emptyList());
            }
            wrapper.in(ErrandTaskEntity::getAssignedRunnerId, runnerIds);
        }

        wrapper.orderByDesc(ErrandTaskEntity::getGmtCreate);
        Page<ErrandTaskEntity> page = new Page<>(pageNo, pageSize);
        Page<ErrandTaskEntity> result = errandTaskMapper.selectPage(page, wrapper);

        Map<Long, String> accountMap = buildAccountMap(result.getRecords());
        List<AdminOrderVO> records = new ArrayList<>();
        for (ErrandTaskEntity entity : result.getRecords()) {
            AdminOrderVO vo = new AdminOrderVO();
            vo.setTaskId(String.valueOf(entity.getTaskId()));
            vo.setTitle(entity.getTitle());
            vo.setStatus(entity.getStatus());
            vo.setRewardAmountFen(entity.getRewardAmountFen());
            vo.setPublisherId(entity.getPublisherId() == null ? null : String.valueOf(entity.getPublisherId()));
            vo.setPublisherAccount(maskAccount(accountMap.get(entity.getPublisherId())));
            vo.setAssignedRunnerId(entity.getAssignedRunnerId() == null ? null : String.valueOf(entity.getAssignedRunnerId()));
            vo.setRunnerAccount(maskAccount(accountMap.get(entity.getAssignedRunnerId())));
            vo.setCreatedAt(entity.getGmtCreate() == null ? null : entity.getGmtCreate().toString());
            vo.setGrabbedAt(entity.getGrabbedAt() == null ? null : entity.getGrabbedAt().toString());
            vo.setExpectFinishAt(entity.getExpectFinishAt() == null ? null : entity.getExpectFinishAt().toString());
            vo.setRepublishCount(entity.getRepublishCount());
            records.add(vo);
        }
        return new PageData<>(pageNo, pageSize, result.getTotal(), records);
    }

    public PageData<AdminUserVO> queryUsers(AdminUserQuery query) {
        int pageNo = query.getPageNo() == null || query.getPageNo() < 1 ? 1 : query.getPageNo();
        int pageSize = query.getPageSize() == null ? 20 : Math.max(1, Math.min(100, query.getPageSize()));

        LambdaQueryWrapper<SysUserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.notIn(SysUserEntity::getRole, "ADMIN", "SUPER_ADMIN");

        if (query.getRole() != null && !query.getRole().trim().isEmpty()) {
            wrapper.eq(SysUserEntity::getRole, query.getRole().trim().toUpperCase());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SysUserEntity::getStatus, query.getStatus());
        }
        if (query.getAccount() != null && !query.getAccount().trim().isEmpty()) {
            wrapper.like(SysUserEntity::getAccount, query.getAccount().trim());
        }

        wrapper.orderByDesc(SysUserEntity::getGmtCreate);
        Page<SysUserEntity> page = new Page<>(pageNo, pageSize);
        Page<SysUserEntity> result = sysUserMapper.selectPage(page, wrapper);

        List<AdminUserVO> records = new ArrayList<>();
        for (SysUserEntity entity : result.getRecords()) {
            AdminUserVO vo = new AdminUserVO();
            vo.setId(String.valueOf(entity.getId()));
            vo.setAccount(maskAccount(entity.getAccount()));
            vo.setRole(entity.getRole());
            vo.setStatus(entity.getStatus());
            vo.setCreatedAt(entity.getGmtCreate() == null ? null : entity.getGmtCreate().toString());
            vo.setModifiedAt(entity.getGmtModify() == null ? null : entity.getGmtModify().toString());
            records.add(vo);
        }

        return new PageData<>(pageNo, pageSize, result.getTotal(), records);
    }

    private List<Long> findUserIdsByAccountLike(String accountLike) {
        List<SysUserEntity> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUserEntity>()
                .like(SysUserEntity::getAccount, accountLike)
                .select(SysUserEntity::getId));
        return users.stream().map(SysUserEntity::getId).collect(Collectors.toList());
    }

    private Map<Long, String> buildAccountMap(List<ErrandTaskEntity> tasks) {
        Set<Long> ids = tasks.stream()
                .flatMap(t -> java.util.stream.Stream.of(t.getPublisherId(), t.getAssignedRunnerId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysUserEntity> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUserEntity>()
                .in(SysUserEntity::getId, ids)
                .select(SysUserEntity::getId, SysUserEntity::getAccount));
        Map<Long, String> map = new HashMap<>();
        for (SysUserEntity user : users) {
            map.put(user.getId(), user.getAccount());
        }
        return map;
    }

    private String maskAccount(String account) {
        Boolean enabled = errandProperties.getSecurity().getMaskAccountEnabled();
        if (!Boolean.TRUE.equals(enabled) || account == null || account.isEmpty()) {
            return account;
        }
        if (account.length() <= 2) {
            return account.charAt(0) + "*";
        }
        String start = account.substring(0, 1);
        String end = account.substring(account.length() - 1);
        return start + "****" + end;
    }
}
