package org.example.errand.dto;

public class MyOrderQuery {
    private Integer pageNo = 1;
    private Integer pageSize = 5;
    private String keyword;
    private String filter; // "published" | "grabbed" — 不传则查全部关联订单

    public Integer getPageNo() { return pageNo; }
    public void setPageNo(Integer pageNo) { this.pageNo = pageNo; }

    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public String getFilter() { return filter; }
    public void setFilter(String filter) { this.filter = filter; }
}
