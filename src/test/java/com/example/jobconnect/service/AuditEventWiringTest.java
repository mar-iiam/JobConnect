package com.example.jobconnect.service;

import com.example.jobconnect.event.JobCreatedEvent;
import com.example.jobconnect.event.UserLoggedInEvent;
import com.example.jobconnect.model.document.JobLog;
import com.example.jobconnect.model.document.UserLog;
import com.example.jobconnect.repository.mongo.JobLogRepository;
import com.example.jobconnect.repository.mongo.UserLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Checks the Spring wiring that unit tests can't: events published as records
 * reach AuditService's listeners (declared on the event interfaces), including
 * when published outside a transaction (login).
 */
@SpringJUnitConfig(AuditEventWiringTest.Config.class)
class AuditEventWiringTest {

    @Configuration
    @EnableTransactionManagement   // registers the @TransactionalEventListener factory, as in the app
    @Import(AuditService.class)
    static class Config {
    }

    @Autowired
    ApplicationEventPublisher publisher;

    @MockitoBean
    UserLogRepository userLogRepository;

    @MockitoBean
    JobLogRepository jobLogRepository;

    @Test
    void userEvent_ShouldReachUserListener_OutsideTransaction() {
        publisher.publishEvent(new UserLoggedInEvent("ahmed", "127.0.0.1"));

        verify(userLogRepository).save(any(UserLog.class));
        verifyNoInteractions(jobLogRepository);
    }

    @Test
    void jobEvent_ShouldReachJobListener() {
        publisher.publishEvent(new JobCreatedEvent(1L, "Java Dev", 3L, "employer1"));

        verify(jobLogRepository).save(any(JobLog.class));
        verifyNoInteractions(userLogRepository);
    }
}
