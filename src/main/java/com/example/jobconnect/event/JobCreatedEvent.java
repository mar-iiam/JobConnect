package com.example.jobconnect.event;

import com.example.jobconnect.model.document.JobLog;
import com.example.jobconnect.model.entity.Job;

public record JobCreatedEvent(Long jobId, String jobTitle, Long employerId, String performedBy)
        implements JobAuditEvent {

    public static JobCreatedEvent of(Job job, String performedBy) {
        return new JobCreatedEvent(job.getId(), job.getTitle(),
                job.getEmployer() != null ? job.getEmployer().getId() : null, performedBy);
    }

    @Override
    public JobLog.JobLogAction action() {
        return JobLog.JobLogAction.JOB_CREATED;
    }
}
