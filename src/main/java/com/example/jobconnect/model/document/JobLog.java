package com.example.jobconnect.model.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "job_logs")
public class JobLog {

    @Id
    private String id;

    @Indexed
    private Long jobId;

    private String jobTitle;

    @Indexed
    private Long employerId;

    // username of the user who performed the action
    private String performedBy;

    private JobLogAction action;

    private Instant timestamp;

    public enum JobLogAction {
        JOB_CREATED,
        JOB_DELETED
    }
}
