package com.aether.controlplane.job.repository;

import com.aether.controlplane.job.entity.JobAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JobAttemptRepository extends JpaRepository<JobAttempt, UUID> {
}
