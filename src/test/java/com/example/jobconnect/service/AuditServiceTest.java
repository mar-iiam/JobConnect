package com.example.jobconnect.service;

import com.example.jobconnect.model.document.JobLog;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.EmploymentType;
import com.example.jobconnect.model.entity.Job;
import com.example.jobconnect.repository.mongo.JobLogRepository;
import com.example.jobconnect.repository.mongo.UserLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    UserLogRepository userLogRepository;

    @Mock
    JobLogRepository jobLogRepository;

    @InjectMocks
    AuditService auditService;

    private Job job() {
        Job job = new Job("Java Dev", "Build APIs", "Java", new BigDecimal("5000"),
                "Cairo", EmploymentType.FULL_TIME);
        job.setId(10L);
        job.setEmployer(Employer.builder().id(3L).build());
        return job;
    }

    @Test
    void logJobCreated_ShouldSaveCreatedEvent() {
        Instant before = Instant.now();

        auditService.logJobCreated(job(), "employer1");

        ArgumentCaptor<JobLog> captor = ArgumentCaptor.forClass(JobLog.class);
        verify(jobLogRepository).save(captor.capture());
        JobLog log = captor.getValue();

        assertEquals(JobLog.JobLogAction.JOB_CREATED, log.getAction());
        assertEquals(10L, log.getJobId());
        assertEquals("Java Dev", log.getJobTitle());
        assertEquals(3L, log.getEmployerId());
        assertEquals("employer1", log.getPerformedBy());
        assertNotNull(log.getTimestamp());
        assertFalse(log.getTimestamp().isBefore(before));
    }

    @Test
    void logJobDeleted_ShouldSaveDeletedEvent() {
        auditService.logJobDeleted(job(), "employer1");

        ArgumentCaptor<JobLog> captor = ArgumentCaptor.forClass(JobLog.class);
        verify(jobLogRepository).save(captor.capture());

        assertEquals(JobLog.JobLogAction.JOB_DELETED, captor.getValue().getAction());
        assertEquals(10L, captor.getValue().getJobId());
    }

    @Test
    void logJob_ShouldHandleJobWithoutEmployer() {
        Job job = job();
        job.setEmployer(null);

        auditService.logJobCreated(job, "employer1");

        ArgumentCaptor<JobLog> captor = ArgumentCaptor.forClass(JobLog.class);
        verify(jobLogRepository).save(captor.capture());
        assertNull(captor.getValue().getEmployerId());
    }

    @Test
    void logJob_ShouldNotThrow_WhenMongoFails() {
        when(jobLogRepository.save(any(JobLog.class)))
                .thenThrow(new RuntimeException("Mongo is down"));

        assertDoesNotThrow(() -> auditService.logJobCreated(job(), "employer1"));
        assertDoesNotThrow(() -> auditService.logJobDeleted(job(), "employer1"));
    }

    @Test
    void jobEvents_ShouldNotTouchUserLogs() {
        auditService.logJobCreated(job(), "employer1");

        verifyNoInteractions(userLogRepository);
    }
}
