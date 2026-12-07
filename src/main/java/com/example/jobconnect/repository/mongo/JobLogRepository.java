package com.example.jobconnect.repository.mongo;

import com.example.jobconnect.model.document.JobLog;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * Append-only audit log: only the operations callers need are exposed.
 * Extends the marker Repository (not MongoRepository) on purpose, so audit
 * entries cannot be updated or deleted through this interface.
 */
public interface JobLogRepository extends Repository<JobLog, String> {

    JobLog save(JobLog log);

    List<JobLog> findByJobIdOrderByTimestampDesc(Long jobId);

    List<JobLog> findByEmployerIdOrderByTimestampDesc(Long employerId);
}
