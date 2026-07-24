package org.example.errand.dto;

import java.math.BigDecimal;

public class OpenTaskQuery {

    private Integer pageNo = 1;
    private Integer pageSize = 20;
    private BigDecimal runnerLatitude;
    private BigDecimal runnerLongitude;
    private String keyword;
    private Long excludePublisherId;

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public BigDecimal getRunnerLatitude() {
        return runnerLatitude;
    }

    public void setRunnerLatitude(BigDecimal runnerLatitude) {
        this.runnerLatitude = runnerLatitude;
    }

    public BigDecimal getRunnerLongitude() {
        return runnerLongitude;
    }

    public void setRunnerLongitude(BigDecimal runnerLongitude) {
        this.runnerLongitude = runnerLongitude;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getExcludePublisherId() {
        return excludePublisherId;
    }

    public void setExcludePublisherId(Long excludePublisherId) {
        this.excludePublisherId = excludePublisherId;
    }
}
