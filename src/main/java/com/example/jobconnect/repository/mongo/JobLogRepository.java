package com.example.jobconnect.repository.mongo;

import com.example.jobconnect.model.document.JobLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface JobLogRepository extends MongoRepository<JobLog, String> {

    List<JobLog> findByJobIdOrderByTimestampDesc(Long jobId);

    List<JobLog> findByEmployerIdOrderByTimestampDesc(Long employerId);
}
