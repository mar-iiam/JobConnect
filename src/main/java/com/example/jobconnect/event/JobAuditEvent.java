package com.example.jobconnect.event;

import com.example.jobconnect.model.document.JobLog;

/**
 * A job event that should be written to the job audit log.
 * Events carry a snapshot of the job's values (not the entity), so they stay
 * valid after the transaction ends or the job is deleted.
 * To audit a new kind of job event, add a record implementing this interface
 * (and its JobLogAction); AuditService handles it without changes.
 */
public interface JobAuditEvent {

    Long jobId();

    String jobTitle();

    Long employerId();

    String performedBy();

    JobLog.JobLogAction action();
}
