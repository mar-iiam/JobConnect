package com.example.jobconnect.service;

import com.example.jobconnect.model.document.JobLog;
import com.example.jobconnect.model.document.UserLog;
import com.example.jobconnect.model.entity.Job;
import com.example.jobconnect.repository.mongo.JobLogRepository;
import com.example.jobconnect.repository.mongo.UserLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
public class AuditService {

    private final UserLogRepository userLogRepository;
    private final JobLogRepository jobLogRepository;

    public AuditService(UserLogRepository userLogRepository,
                        JobLogRepository jobLogRepository) {
        this.userLogRepository = userLogRepository;
        this.jobLogRepository = jobLogRepository;
    }

    public void logRegistration(
            String email,
            String ipAddress) {

        UserLog log = new UserLog();


        log.setEmail(email);
        log.setAction(UserLog.UserLogAction.REGISTRATION);
        log.setTimestamp(Instant.now());
        log.setIpAddress(ipAddress);

        userLogRepository.save(log);
    }

    public void logLogin(
            String email,
            String ipAddress) {

        UserLog log = new UserLog();
        log.setEmail(email);
        log.setAction(UserLog.UserLogAction.LOGIN);
        log.setTimestamp(Instant.now());
        log.setIpAddress(ipAddress);

        userLogRepository.save(log);
    }

    // ---------- job audit ----------

    public void logJobCreated(Job job, String username) {
        saveJobLog(job, username, JobLog.JobLogAction.JOB_CREATED);
    }

    public void logJobDeleted(Job job, String username) {
        saveJobLog(job, username, JobLog.JobLogAction.JOB_DELETED);
    }

    /**
     * Audit logging must never break the main operation:
     * if MongoDB is down, the job is still created/deleted in MySQL
     * and the failure is only written to the application log.
     */
    private void saveJobLog(Job job, String username, JobLog.JobLogAction action) {
        try {
            JobLog jobLog = JobLog.builder()
                    .jobId(job.getId())
                    .jobTitle(job.getTitle())
                    .employerId(job.getEmployer() != null ? job.getEmployer().getId() : null)
                    .performedBy(username)
                    .action(action)
                    .timestamp(Instant.now())
                    .build();

            jobLogRepository.save(jobLog);
        } catch (Exception ex) {
            log.warn("Failed to write {} audit log for job {}", action, job.getId(), ex);
        }
    }
}
