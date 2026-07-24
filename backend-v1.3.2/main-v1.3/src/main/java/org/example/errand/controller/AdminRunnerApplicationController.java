package org.example.errand.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.errand.common.ApiResult;
import org.example.errand.common.RequestContext;
import org.example.errand.dto.RunnerApplicationReviewRequest;
import org.example.errand.entity.RunnerApplicationEntity;
import org.example.errand.entity.SysUserEntity;
import org.example.errand.service.support.AccessPolicyService;
import org.example.errand.service.support.RunnerApplicationDomainService;
import org.example.errand.vo.RunnerApplicationVO;
import org.example.mapper.errand.SysUserMapper;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Validated
@RestController
@RequestMapping("/api/v1/admin/runner-applications")
public class AdminRunnerApplicationController {

    @Resource
    private AccessPolicyService accessPolicyService;

    @Resource
    private RunnerApplicationDomainService runnerApplicationDomainService;

    @Resource
    private SysUserMapper sysUserMapper;

    @GetMapping
    public ApiResult<List<RunnerApplicationVO>> listPending(@RequestParam(value = "limit", required = false) Integer limit,
                                                            @RequestParam(value = "keyword", required = false) String keyword) {
        accessPolicyService.ensureAdminAccess(RequestContext.getRole());
        int size = limit == null ? 50 : Math.max(1, Math.min(limit, 200));
        List<RunnerApplicationEntity> entities = runnerApplicationDomainService.listPending(size, keyword);
        Map<Long, String> accountMap = buildAccountMap(entities);
        List<RunnerApplicationVO> result = new ArrayList<>();
        for (RunnerApplicationEntity entity : entities) {
            RunnerApplicationVO vo = toVO(entity);
            vo.setUserAccount(accountMap.get(entity.getUserId()));
            result.add(vo);
        }
        return ApiResult.success(result);
    }

    private Map<Long, String> buildAccountMap(List<RunnerApplicationEntity> entities) {
        Set<Long> userIds = entities.stream().map(RunnerApplicationEntity::getUserId).collect(Collectors.toSet());
        if (userIds.isEmpty()) return new HashMap<>();
        List<SysUserEntity> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUserEntity>()
                .in(SysUserEntity::getId, userIds)
                .select(SysUserEntity::getId, SysUserEntity::getAccount));
        Map<Long, String> map = new HashMap<>();
        for (SysUserEntity user : users) {
            map.put(user.getId(), user.getAccount());
        }
        return map;
    }

    @PostMapping("/{applicationId}/approve")
    public ApiResult<Boolean> approve(@PathVariable("applicationId") Long applicationId,
                                      @Valid @RequestBody(required = false) RunnerApplicationReviewRequest request) {
        accessPolicyService.ensureAdminAccess(RequestContext.getRole());
        String reason = request == null ? null : request.getReviewReason();
        runnerApplicationDomainService.approve(applicationId, RequestContext.getUserId(), reason);
        return ApiResult.success(Boolean.TRUE);
    }

    @PostMapping("/{applicationId}/reject")
    public ApiResult<Boolean> reject(@PathVariable("applicationId") Long applicationId,
                                     @Valid @RequestBody(required = false) RunnerApplicationReviewRequest request) {
        accessPolicyService.ensureAdminAccess(RequestContext.getRole());
        String reason = request == null ? null : request.getReviewReason();
        runnerApplicationDomainService.reject(applicationId, RequestContext.getUserId(), reason);
        return ApiResult.success(Boolean.TRUE);
    }

    private RunnerApplicationVO toVO(RunnerApplicationEntity entity) {
        RunnerApplicationVO vo = new RunnerApplicationVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setApplyStatus(entity.getApplyStatus());
        vo.setApplyReason(entity.getApplyReason());
        vo.setReviewerId(entity.getReviewerId());
        vo.setReviewTime(entity.getReviewTime() == null ? null : entity.getReviewTime().toString());
        vo.setReviewReason(entity.getReviewReason());
        return vo;
    }
}
