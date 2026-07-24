package org.example.errand.dto;

import javax.validation.constraints.Size;

public class RunnerApplicationReviewRequest {

    @Size(max = 255)
    private String reviewReason;

    public String getReviewReason() {
        return reviewReason;
    }

    public void setReviewReason(String reviewReason) {
        this.reviewReason = reviewReason;
    }
}
