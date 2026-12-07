package com.example.jobconnect.event;

import com.example.jobconnect.model.document.JobLog;
import com.example.jobconnect.model.entity.Job;

public record JobDeletedEvent(Long jobId, String jobTitle, Long employerId, String performedBy)
        implements JobAuditEvent {

    public static JobDeletedEvent of(Job job, String performedBy) {
        return new JobDeletedEvent(job.getId(), job.getTitle(),
                job.getEmployer() != null ? job.getEmployer().getId() : null, performedBy);
    }

    @Override
    public JobLog.JobLogAction action() {
        return JobLog.JobLogAction.JOB_DELETED;
    }
}
