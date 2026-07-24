package org.example.errand.entity;

public class TaskStatus {
    public static final String NEW = "NEW";
    public static final String ASSIGNED = "ASSIGNED";
    public static final String COMPLETED = "COMPLETED";
    public static final String REPUBLISHED = "REPUBLISHED";
    public static final String TIMEOUT = "TIMEOUT";
    public static final String CANCELLED = "CANCELLED";

    public static final String API_OPEN = "OPEN";
    public static final String API_GRABBED = "GRABBED";
    public static final String API_COMPLETED = "COMPLETED";
    public static final String API_TIMEOUT = "TIMEOUT";

    private TaskStatus() {
    }
}
