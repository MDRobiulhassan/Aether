package com.aether.controlplane.job;

public enum JobStatus {
    PENDING,
    QUEUED,
    RUNNING,
    SUCCEEDED,
    FAILED,
    RETRYING,
    CANCELLED,
    TIMED_OUT
}
