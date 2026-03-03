package ru.parking.parking_backend.entity;

public class OutboxStatuses {
    private OutboxStatuses() {}

    public static final String NEW = "NEW";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";
}
