package org.example.errand.mq;

import java.io.Serializable;

public class TaskTimeoutPayload implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long taskId;
    private Long grabRecordId;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getGrabRecordId() {
        return grabRecordId;
    }

    public void setGrabRecordId(Long grabRecordId) {
        this.grabRecordId = grabRecordId;
    }
}
