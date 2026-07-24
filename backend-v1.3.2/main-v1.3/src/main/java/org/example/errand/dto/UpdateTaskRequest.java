package org.example.errand.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UpdateTaskRequest {

    private String title;
    private String description;
    private String pickupAddress;
    private String deliveryAddress;
    private BigDecimal pickupLatitude;
    private BigDecimal pickupLongitude;
    private BigDecimal deliveryLatitude;
    private BigDecimal deliveryLongitude;
    private Integer rewardAmountFen;
    private Integer acceptTimeoutMinutes;
    private LocalDateTime expectFinishAt;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public BigDecimal getPickupLatitude() { return pickupLatitude; }
    public void setPickupLatitude(BigDecimal pickupLatitude) { this.pickupLatitude = pickupLatitude; }

    public BigDecimal getPickupLongitude() { return pickupLongitude; }
    public void setPickupLongitude(BigDecimal pickupLongitude) { this.pickupLongitude = pickupLongitude; }

    public BigDecimal getDeliveryLatitude() { return deliveryLatitude; }
    public void setDeliveryLatitude(BigDecimal deliveryLatitude) { this.deliveryLatitude = deliveryLatitude; }

    public BigDecimal getDeliveryLongitude() { return deliveryLongitude; }
    public void setDeliveryLongitude(BigDecimal deliveryLongitude) { this.deliveryLongitude = deliveryLongitude; }

    public Integer getRewardAmountFen() { return rewardAmountFen; }
    public void setRewardAmountFen(Integer rewardAmountFen) { this.rewardAmountFen = rewardAmountFen; }

    public Integer getAcceptTimeoutMinutes() { return acceptTimeoutMinutes; }
    public void setAcceptTimeoutMinutes(Integer acceptTimeoutMinutes) { this.acceptTimeoutMinutes = acceptTimeoutMinutes; }

    public LocalDateTime getExpectFinishAt() { return expectFinishAt; }
    public void setExpectFinishAt(LocalDateTime expectFinishAt) { this.expectFinishAt = expectFinishAt; }
}
