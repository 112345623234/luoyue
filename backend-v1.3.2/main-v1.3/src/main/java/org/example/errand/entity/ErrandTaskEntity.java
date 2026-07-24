package org.example.errand.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("errand_task")
public class ErrandTaskEntity implements Serializable {

    @TableId(value = "task_id", type = IdType.AUTO)
    private Long taskId;

    @TableField("title")
    private String title;

    @TableField("description")
    private String description;

    @TableField("pickup_address")
    private String pickupAddress;

    @TableField("delivery_address")
    private String deliveryAddress;

    @TableField("pickup_latitude")
    private BigDecimal pickupLatitude;

    @TableField("pickup_longitude")
    private BigDecimal pickupLongitude;

    @TableField("delivery_latitude")
    private BigDecimal deliveryLatitude;

    @TableField("delivery_longitude")
    private BigDecimal deliveryLongitude;

    @TableField("reward_amount_fen")
    private Integer rewardAmountFen;

    @TableField("publisher_id")
    private Long publisherId;

    @TableField("assigned_runner_id")
    private Long assignedRunnerId;

    @TableField("status")
    private String status;

    @TableField("accept_timeout_minutes")
    private Integer acceptTimeoutMinutes;

    @TableField("grabbed_at")
    private LocalDateTime grabbedAt;

    @TableField("expect_finish_at")
    private LocalDateTime expectFinishAt;

    @TableField("republish_count")
    private Integer republishCount;

    @TableField(value = "gmt_create", fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    @TableField(value = "gmt_modify", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModify;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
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

    public BigDecimal getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(BigDecimal pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public BigDecimal getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(BigDecimal pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public BigDecimal getDeliveryLatitude() {
        return deliveryLatitude;
    }

    public void setDeliveryLatitude(BigDecimal deliveryLatitude) {
        this.deliveryLatitude = deliveryLatitude;
    }

    public BigDecimal getDeliveryLongitude() {
        return deliveryLongitude;
    }

    public void setDeliveryLongitude(BigDecimal deliveryLongitude) {
        this.deliveryLongitude = deliveryLongitude;
    }

    public Integer getRewardAmountFen() {
        return rewardAmountFen;
    }

    public void setRewardAmountFen(Integer rewardAmountFen) {
        this.rewardAmountFen = rewardAmountFen;
    }

    public Long getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(Long publisherId) {
        this.publisherId = publisherId;
    }

    public Long getAssignedRunnerId() {
        return assignedRunnerId;
    }

    public void setAssignedRunnerId(Long assignedRunnerId) {
        this.assignedRunnerId = assignedRunnerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getAcceptTimeoutMinutes() {
        return acceptTimeoutMinutes;
    }

    public void setAcceptTimeoutMinutes(Integer acceptTimeoutMinutes) {
        this.acceptTimeoutMinutes = acceptTimeoutMinutes;
    }

    public LocalDateTime getGrabbedAt() {
        return grabbedAt;
    }

    public void setGrabbedAt(LocalDateTime grabbedAt) {
        this.grabbedAt = grabbedAt;
    }

    public LocalDateTime getExpectFinishAt() {
        return expectFinishAt;
    }

    public void setExpectFinishAt(LocalDateTime expectFinishAt) {
        this.expectFinishAt = expectFinishAt;
    }

    public Integer getRepublishCount() {
        return republishCount;
    }

    public void setRepublishCount(Integer republishCount) {
        this.republishCount = republishCount;
    }

    public LocalDateTime getGmtCreate() {
        return gmtCreate;
    }

    public void setGmtCreate(LocalDateTime gmtCreate) {
        this.gmtCreate = gmtCreate;
    }

    public LocalDateTime getGmtModify() {
        return gmtModify;
    }

    public void setGmtModify(LocalDateTime gmtModify) {
        this.gmtModify = gmtModify;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
