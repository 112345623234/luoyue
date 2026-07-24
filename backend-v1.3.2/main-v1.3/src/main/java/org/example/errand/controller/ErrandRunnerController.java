package org.example.errand.controller;

import org.example.errand.common.ApiResult;
import org.example.errand.common.BizException;
import org.example.errand.common.ErrorCode;
import org.example.errand.common.RequestContext;
import org.example.errand.dto.RunnerApplyRequest;
import org.example.errand.dto.UpdateRunnerProfileRequest;
import org.example.errand.entity.RunnerApplicationEntity;
import org.example.errand.service.ErrandTaskService;
import org.example.errand.service.support.AccessPolicyService;
import org.example.errand.service.support.RunnerApplicationDomainService;
import org.example.errand.vo.RunnerApplicationVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/v1/runners")
public class ErrandRunnerController {

    @Resource
    private ErrandTaskService errandTaskService;

    @Resource
    private AccessPolicyService accessPolicyService;

    @Resource
    private RunnerApplicationDomainService runnerApplicationDomainService;

    @PostMapping("/apply")
    public ApiResult<RunnerApplicationVO> applyRunner(@Valid @RequestBody RunnerApplyRequest request) {
        accessPolicyService.ensureStudentAccess(RequestContext.getRole());
        RunnerApplicationEntity entity = runnerApplicationDomainService.submit(RequestContext.getUserId(), request.getApplyReason());
        return ApiResult.success(toVO(entity));
    }

    @GetMapping("/apply/latest")
    public ApiResult<RunnerApplicationVO> getLatestApplication() {
        RunnerApplicationEntity entity = runnerApplicationDomainService.findLatestByUserId(RequestContext.getUserId());
        if (entity == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "RUNNER_APPLICATION_NOT_FOUND");
        }
        return ApiResult.success(toVO(entity));
    }

    @GetMapping("/apply/{applicationId}")
    public ApiResult<RunnerApplicationVO> getRunnerApplication(@PathVariable("applicationId") Long applicationId) {
        RunnerApplicationEntity entity = runnerApplicationDomainService.findById(applicationId);
        if (entity == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "RUNNER_APPLICATION_NOT_FOUND");
        }
        if (!entity.getUserId().equals(RequestContext.getUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "FORBIDDEN_APPLICATION_ACCESS");
        }
        return ApiResult.success(toVO(entity));
    }

    @PostMapping("/profile")
    public ApiResult<Boolean> updateProfile(@Valid @RequestBody UpdateRunnerProfileRequest request) {
        accessPolicyService.ensureRunnerAccess(RequestContext.getRole());
        errandTaskService.updateRunnerProfile(RequestContext.getUserId(), request);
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
