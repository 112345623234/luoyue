package org.example.errand.service.support;

import org.example.errand.entity.TaskStatus;
import org.example.errand.entity.ErrandTaskEntity;
import org.example.errand.vo.TaskVO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TaskViewAssembler {

    public TaskVO toTaskVO(ErrandTaskEntity task, Double score) {
        TaskVO vo = new TaskVO();
        vo.setTaskId(String.valueOf(task.getTaskId()));
        vo.setTitle(task.getTitle());
        vo.setDescription(task.getDescription());
        vo.setPickupAddress(task.getPickupAddress());
        vo.setDeliveryAddress(task.getDeliveryAddress());
        vo.setPickupLatitude(task.getPickupLatitude());
        vo.setPickupLongitude(task.getPickupLongitude());
        vo.setDeliveryLatitude(task.getDeliveryLatitude());
        vo.setDeliveryLongitude(task.getDeliveryLongitude());
        vo.setRewardAmountFen(task.getRewardAmountFen());
        vo.setStatus(toApiStatus(task.getStatus()));
        vo.setPublisherId(task.getPublisherId() == null ? null : String.valueOf(task.getPublisherId()));
        vo.setUserId(vo.getPublisherId());
        vo.setAssignedRunnerId(task.getAssignedRunnerId() == null ? null : String.valueOf(task.getAssignedRunnerId()));
        vo.setRunnerId(vo.getAssignedRunnerId());
        vo.setCreatedAt(task.getGmtCreate() == null ? null : task.getGmtCreate().toString());
        vo.setGrabbedAt(task.getGrabbedAt() == null ? null : task.getGrabbedAt().toString());
        vo.setGrabTime(vo.getGrabbedAt());
        vo.setCompleteTime(TaskStatus.COMPLETED.equals(task.getStatus()) ? (task.getGmtModify() == null ? null : task.getGmtModify().toString()) : null);
        vo.setExpectFinishAt(task.getExpectFinishAt() == null ? null : task.getExpectFinishAt().toString());
        vo.setAcceptTimeoutAt(resolveAcceptTimeoutAt(task));
        vo.setRepublishCount(task.getRepublishCount());
        vo.setMatchScore(score);
        return vo;
    }

    private String resolveAcceptTimeoutAt(ErrandTaskEntity task) {
        if (task.getGrabbedAt() == null || task.getAcceptTimeoutMinutes() == null) {
            return null;
        }
        LocalDateTime timeoutAt = task.getGrabbedAt().plusMinutes(task.getAcceptTimeoutMinutes());
        return timeoutAt.toString();
    }

    private String toApiStatus(String status) {
        if (TaskStatus.NEW.equals(status) || TaskStatus.REPUBLISHED.equals(status)) {
            return TaskStatus.API_OPEN;
        }
        if (TaskStatus.ASSIGNED.equals(status)) {
            return TaskStatus.API_GRABBED;
        }
        if (TaskStatus.COMPLETED.equals(status)) {
            return TaskStatus.API_COMPLETED;
        }
        if (TaskStatus.TIMEOUT.equals(status)) {
            return TaskStatus.API_TIMEOUT;
        }
        return status;
    }
}
