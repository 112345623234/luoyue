package org.example.errand.controller;

import org.example.errand.common.ApiResult;
import org.example.errand.common.RequestContext;
import org.example.errand.service.support.AccessPolicyService;
import org.example.errand.service.support.AdminUserManagementService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserManagementController {

    @Resource
    private AccessPolicyService accessPolicyService;

    @Resource
    private AdminUserManagementService adminUserManagementService;

    @PostMapping("/{userId}/demote")
    public ApiResult<Boolean> demoteRunner(@PathVariable("userId") Long userId) {
        accessPolicyService.ensureAdminAccess(RequestContext.getRole());
        adminUserManagementService.demoteRunner(RequestContext.getUserId(), userId);
        return ApiResult.success(Boolean.TRUE);
    }

    @PostMapping("/{userId}/delete")
    public ApiResult<Boolean> deleteUser(@PathVariable("userId") Long userId) {
        accessPolicyService.ensureAdminAccess(RequestContext.getRole());
        adminUserManagementService.deleteUser(RequestContext.getUserId(), userId);
        return ApiResult.success(Boolean.TRUE);
    }
}
