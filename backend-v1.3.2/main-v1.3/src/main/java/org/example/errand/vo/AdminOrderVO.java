package org.example.errand.vo;

public class AdminOrderVO {
    private String taskId;
    private String title;
    private String status;
    private Integer rewardAmountFen;
    private String publisherId;
    private String publisherAccount;
    private String assignedRunnerId;
    private String runnerAccount;
    private String createdAt;
    private String grabbedAt;
    private String expectFinishAt;
    private Integer republishCount;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getRewardAmountFen() {
        return rewardAmountFen;
    }

    public void setRewardAmountFen(Integer rewardAmountFen) {
        this.rewardAmountFen = rewardAmountFen;
    }

    public String getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(String publisherId) {
        this.publisherId = publisherId;
    }

    public String getPublisherAccount() {
        return publisherAccount;
    }

    public void setPublisherAccount(String publisherAccount) {
        this.publisherAccount = publisherAccount;
    }

    public String getAssignedRunnerId() {
        return assignedRunnerId;
    }

    public void setAssignedRunnerId(String assignedRunnerId) {
        this.assignedRunnerId = assignedRunnerId;
    }

    public String getRunnerAccount() {
        return runnerAccount;
    }

    public void setRunnerAccount(String runnerAccount) {
        this.runnerAccount = runnerAccount;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getGrabbedAt() {
        return grabbedAt;
    }

    public void setGrabbedAt(String grabbedAt) {
        this.grabbedAt = grabbedAt;
    }

    public String getExpectFinishAt() {
        return expectFinishAt;
    }

    public void setExpectFinishAt(String expectFinishAt) {
        this.expectFinishAt = expectFinishAt;
    }

    public Integer getRepublishCount() {
        return republishCount;
    }

    public void setRepublishCount(Integer republishCount) {
        this.republishCount = republishCount;
    }
}
