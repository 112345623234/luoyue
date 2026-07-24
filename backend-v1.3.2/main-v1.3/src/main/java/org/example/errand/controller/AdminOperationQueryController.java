package org.example.errand.controller;

import org.example.errand.common.ApiResult;
import org.example.errand.common.PageData;
import org.example.errand.common.RequestContext;
import org.example.errand.dto.AdminOrderQuery;
import org.example.errand.dto.AdminUserQuery;
import org.example.errand.service.support.AccessPolicyService;
import org.example.errand.service.support.AdminOperationQueryService;
import org.example.errand.vo.AdminOrderVO;
import org.example.errand.vo.AdminUserVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Validated
@RestController
@RequestMapping("/api/v1/admin")
public class AdminOperationQueryController {

    @Resource
    private AccessPolicyService accessPolicyService;

    @Resource
    private AdminOperationQueryService adminOperationQueryService;

    @GetMapping("/orders")
    public ApiResult<PageData<AdminOrderVO>> queryOrders(@RequestParam(value = "pageNo", required = false) Integer pageNo,
                                                         @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                         @RequestParam(value = "status", required = false) String status,
                                                         @RequestParam(value = "publisherAccount", required = false) String publisherAccount,
                                                         @RequestParam(value = "runnerAccount", required = false) String runnerAccount) {
        accessPolicyService.ensureAdminAccess(RequestContext.getRole());
        AdminOrderQuery query = new AdminOrderQuery();
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        query.setStatus(status);
        query.setPublisherAccount(publisherAccount);
        query.setRunnerAccount(runnerAccount);
        return ApiResult.success(adminOperationQueryService.queryOrders(query));
    }

    @GetMapping("/users")
    public ApiResult<PageData<AdminUserVO>> queryUsers(@RequestParam(value = "pageNo", required = false) Integer pageNo,
                                                       @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                       @RequestParam(value = "role", required = false) String role,
                                                       @RequestParam(value = "status", required = false) Integer status,
                                                       @RequestParam(value = "account", required = false) String account) {
        accessPolicyService.ensureAdminAccess(RequestContext.getRole());
        AdminUserQuery query = new AdminUserQuery();
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        query.setRole(role);
        query.setStatus(status);
        query.setAccount(account);
        return ApiResult.success(adminOperationQueryService.queryUsers(query));
    }
}
