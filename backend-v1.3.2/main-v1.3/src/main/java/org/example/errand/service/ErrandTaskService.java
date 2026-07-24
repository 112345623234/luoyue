package org.example.errand.service;

import org.example.errand.common.PageData;
import org.example.errand.dto.CreateTaskRequest;
import org.example.errand.dto.MyOrderQuery;
import org.example.errand.dto.OpenTaskQuery;
import org.example.errand.dto.UpdateRunnerProfileRequest;
import org.example.errand.dto.UpdateTaskRequest;
import org.example.errand.vo.MyOrderVO;
import org.example.errand.vo.TaskVO;

public interface ErrandTaskService {
    TaskVO createTask(CreateTaskRequest request, Long publisherId);

    PageData<TaskVO> listOpenTasks(OpenTaskQuery query, Long runnerId);

    TaskVO getTaskDetail(Long taskId);

    TaskVO grabTask(Long taskId, Long runnerId);

    TaskVO completeTask(Long taskId, Long runnerId);

    void updateRunnerProfile(Long runnerId, UpdateRunnerProfileRequest request);

    TaskVO updateTask(Long taskId, UpdateTaskRequest request, Long userId, String role);

    PageData<MyOrderVO> queryMyOrders(MyOrderQuery query, Long userId, String role);

    void handleTaskTimeout(Long taskId, Long grabRecordId);

    TaskVO cancelTask(Long taskId, Long userId, String role);
}
