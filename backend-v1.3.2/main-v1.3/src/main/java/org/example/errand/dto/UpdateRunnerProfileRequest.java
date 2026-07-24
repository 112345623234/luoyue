package org.example.errand.dto;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

public class UpdateRunnerProfileRequest {

    @NotNull
    private BigDecimal latitude;

    @NotNull
    private BigDecimal longitude;

    private Integer reputationScore;

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public Integer getReputationScore() {
        return reputationScore;
    }

    public void setReputationScore(Integer reputationScore) {
        this.reputationScore = reputationScore;
    }
}
