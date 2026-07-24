package org.example.errand.dto;

public class AdminOrderQuery {
    private Integer pageNo = 1;
    private Integer pageSize = 20;
    private String status;
    private String publisherAccount;
    private String runnerAccount;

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
}
