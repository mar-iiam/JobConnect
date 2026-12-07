package com.example.jobconnect.service;

import com.example.jobconnect.event.JobAuditEvent;
import com.example.jobconnect.event.UserAuditEvent;
import com.example.jobconnect.model.document.JobLog;
import com.example.jobconnect.model.document.UserLog;
import com.example.jobconnect.repository.mongo.JobLogRepository;
import com.example.jobconnect.repository.mongo.UserLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;

/**
 * Writes audit logs to MongoDB by listening to events published by the services.
 * Services don't know auditing exists; they only publish events.
 *
 * - Listeners run after the publishing transaction commits, so a rolled-back
 *   operation is never audited. fallbackExecution = true also handles events
 *   published outside a transaction (e.g. login).
 * - Audit logging must never break the main operation: if MongoDB is down,
 *   the failure is only written to the application log.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final UserLogRepository userLogRepository;
    private final JobLogRepository jobLogRepository;

    @TransactionalEventListener(fallbackExecution = true)
    public void onUserEvent(UserAuditEvent event) {
        try {
            UserLog userLog = new UserLog();
            userLog.setUserId(event.userId());
            userLog.setUsername(event.username());
            userLog.setEmail(event.email());
            userLog.setAction(event.action());
            userLog.setTimestamp(Instant.now());
            userLog.setIpAddress(event.ipAddress());

            userLogRepository.save(userLog);
        } catch (Exception ex) {
            log.warn("Failed to write {} audit log for {}", event.action(), event.username(), ex);
        }
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void onJobEvent(JobAuditEvent event) {
        try {
            JobLog jobLog = JobLog.builder()
                    .jobId(event.jobId())
                    .jobTitle(event.jobTitle())
                    .employerId(event.employerId())
                    .performedBy(event.performedBy())
                    .action(event.action())
                    .timestamp(Instant.now())
                    .build();

            jobLogRepository.save(jobLog);
        } catch (Exception ex) {
            log.warn("Failed to write {} audit log for job {}", event.action(), event.jobId(), ex);
        }
    }
}
