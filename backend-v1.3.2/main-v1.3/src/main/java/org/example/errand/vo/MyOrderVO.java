package org.example.errand.vo;

public class MyOrderVO {
    private String taskId;
    private String title;
    private String description;
    private String pickupAddress;
    private String deliveryAddress;
    private Integer rewardAmountFen;
    private String status;
    private String publisherAccount;
    private String runnerAccount;
    private String createdAt;
    private String grabbedAt;
    private String completeTime;
    private String expectFinishAt;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public Integer getRewardAmountFen() {
        return rewardAmountFen;
    }

    public void setRewardAmountFen(Integer rewardAmountFen) {
        this.rewardAmountFen = rewardAmountFen;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPublisherAccount() {
        return publisherAccount;
    }

    public void setPublisherAccount(String publisherAccount) {
        this.publisherAccount = publisherAccount;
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

    public String getCompleteTime() {
        return completeTime;
    }

    public void setCompleteTime(String completeTime) {
        this.completeTime = completeTime;
    }

    public String getExpectFinishAt() {
        return expectFinishAt;
    }

    public void setExpectFinishAt(String expectFinishAt) {
        this.expectFinishAt = expectFinishAt;
    }
}
