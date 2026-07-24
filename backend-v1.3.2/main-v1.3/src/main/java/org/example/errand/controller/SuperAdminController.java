package org.example.errand.controller;

import org.example.errand.common.ApiResult;
import org.example.errand.common.RequestContext;
import org.example.errand.dto.CreateAdminRequest;
import org.example.errand.entity.SysUserEntity;
import org.example.errand.service.support.AccessPolicyService;
import org.example.errand.service.support.AdminGovernanceService;
import org.example.errand.vo.AdminAccountVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/v1/super-admin/admins")
public class SuperAdminController {

    @Resource
    private AccessPolicyService accessPolicyService;

    @Resource
    private AdminGovernanceService adminGovernanceService;

    @PostMapping
    public ApiResult<AdminAccountVO> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        accessPolicyService.ensureSuperAdminAccess(RequestContext.getRole());
        adminGovernanceService.ensureSuperAdminExists(RequestContext.getUserId());
        SysUserEntity entity = adminGovernanceService.createAdmin(RequestContext.getUserId(), request.getAccount(), request.getPassword());
        return ApiResult.success(toVO(entity));
    }

    @PostMapping("/{adminId}/disable")
    public ApiResult<Boolean> disableAdmin(@PathVariable("adminId") Long adminId) {
        accessPolicyService.ensureSuperAdminAccess(RequestContext.getRole());
        adminGovernanceService.ensureSuperAdminExists(RequestContext.getUserId());
        adminGovernanceService.disableAdmin(RequestContext.getUserId(), adminId);
        return ApiResult.success(Boolean.TRUE);
    }

    private AdminAccountVO toVO(SysUserEntity entity) {
        AdminAccountVO vo = new AdminAccountVO();
        vo.setId(entity.getId());
        vo.setAccount(entity.getAccount());
        vo.setRole(entity.getRole());
        vo.setStatus(entity.getStatus());
        return vo;
    }
}
