package org.example.errand.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class RunnerApplyRequest {

    @NotBlank
    @Size(max = 255)
    private String applyReason;

    public String getApplyReason() {
        return applyReason;
    }

    public void setApplyReason(String applyReason) {
        this.applyReason = applyReason;
    }
}
