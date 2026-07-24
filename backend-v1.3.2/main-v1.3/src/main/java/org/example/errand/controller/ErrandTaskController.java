package org.example.errand.controller;

import org.example.errand.common.ApiResult;
import org.example.errand.common.PageData;
import org.example.errand.common.RequestContext;
import org.example.errand.dto.CreateTaskRequest;
import org.example.errand.dto.MyOrderQuery;
import org.example.errand.dto.OpenTaskQuery;
import org.example.errand.dto.UpdateTaskRequest;
import org.example.errand.service.ErrandTaskService;
import org.example.errand.service.support.AccessPolicyService;
import org.example.errand.vo.MyOrderVO;
import org.example.errand.vo.TaskVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;

@Validated
@RestController
@RequestMapping("/api/v1/tasks")
public class ErrandTaskController {

    @Resource
    private ErrandTaskService errandTaskService;

    @Resource
    private AccessPolicyService accessPolicyService;

    @PostMapping
    public ApiResult<TaskVO> createTask(@Valid @RequestBody CreateTaskRequest request) {
        accessPolicyService.ensurePublisherAccess(RequestContext.getRole());
        return ApiResult.success(errandTaskService.createTask(request, RequestContext.getUserId()));
    }

    @GetMapping("/open")
    public ApiResult<PageData<TaskVO>> listOpenTasks(@RequestParam(value = "pageNo", required = false) Integer pageNo,
                                                     @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                     @RequestParam(value = "runnerLatitude", required = false) BigDecimal runnerLatitude,
                                                     @RequestParam(value = "runnerLongitude", required = false) BigDecimal runnerLongitude,
                                                     @RequestParam(value = "keyword", required = false) String keyword) {
        OpenTaskQuery query = new OpenTaskQuery();
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        query.setRunnerLatitude(runnerLatitude);
        query.setRunnerLongitude(runnerLongitude);
        query.setKeyword(keyword);
        query.setExcludePublisherId(RequestContext.getUserId());
        return ApiResult.success(errandTaskService.listOpenTasks(query, RequestContext.getUserId()));
    }

    @GetMapping("/{taskId}")
    public ApiResult<TaskVO> getTaskDetail(@PathVariable("taskId") Long taskId) {
        return ApiResult.success(errandTaskService.getTaskDetail(taskId));
    }

    @PostMapping("/{taskId}/grab")
    public ApiResult<TaskVO> grabTask(@PathVariable("taskId") Long taskId) {
        accessPolicyService.ensureRunnerAccess(RequestContext.getRole());
        return ApiResult.success(errandTaskService.grabTask(taskId, RequestContext.getUserId()));
    }

    @PostMapping("/{taskId}/complete")
    public ApiResult<TaskVO> completeTask(@PathVariable("taskId") Long taskId) {
        accessPolicyService.ensureRunnerAccess(RequestContext.getRole());
        return ApiResult.success(errandTaskService.completeTask(taskId, RequestContext.getUserId()));
    }

    @PostMapping("/{taskId}/cancel")
    public ApiResult<TaskVO> cancelTask(@PathVariable("taskId") Long taskId) {
        return ApiResult.success(errandTaskService.cancelTask(taskId, RequestContext.getUserId(), RequestContext.getRole()));
    }

    @PutMapping("/{taskId}")
    public ApiResult<TaskVO> updateTask(@PathVariable("taskId") Long taskId,
                                        @RequestBody UpdateTaskRequest request) {
        return ApiResult.success(errandTaskService.updateTask(taskId, request, RequestContext.getUserId(), RequestContext.getRole()));
    }

    @GetMapping("/my-orders")
    public ApiResult<PageData<MyOrderVO>> queryMyOrders(@RequestParam(value = "pageNo", required = false) Integer pageNo,
                                                        @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                        @RequestParam(value = "keyword", required = false) String keyword,
                                                        @RequestParam(value = "filter", required = false) String filter) {
        MyOrderQuery query = new MyOrderQuery();
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        query.setKeyword(keyword);
        query.setFilter(filter);
        return ApiResult.success(errandTaskService.queryMyOrders(query, RequestContext.getUserId(), RequestContext.getRole()));
    }
}
