package com.example.jobconnect.mapper;

import com.example.jobconnect.dto.request.CreateJobRequest;
import com.example.jobconnect.dto.request.UpdateJobRequest;
import com.example.jobconnect.dto.response.JobResponse;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.EmploymentType;
import com.example.jobconnect.model.entity.Job;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class JobMapperTest {

    private final Employer employer = Employer.builder().id(3L).companyName("Acme").build();

    private Job job() {
        Job job = new Job("Java Dev", "Build APIs", "Java, Spring", new BigDecimal("5000"),
                "Cairo", EmploymentType.FULL_TIME);
        job.setId(10L);
        job.setEmployer(employer);
        return job;
    }

    @Test
    void toJobResponse_copiesAllFields_AndEmployerIdAndCompanyName() {
        JobResponse r = JobMapper.toJobResponse(job());

        assertEquals(10L, r.getId());
        assertEquals("Java Dev", r.getTitle());
        assertEquals("Build APIs", r.getDescription());
        assertEquals("Java, Spring", r.getSkills());
        assertEquals(new BigDecimal("5000"), r.getSalary());
        assertEquals("Cairo", r.getLocation());
        assertEquals(EmploymentType.FULL_TIME, r.getEmploymentType());
        assertEquals(3L, r.getEmployerId());
        assertEquals("Acme", r.getEmployerName());
    }

    @Test
    void toJobResponse_leavesEmployerFieldsNull_WhenJobHasNoEmployer() {
        Job job = job();
        job.setEmployer(null);

        JobResponse r = JobMapper.toJobResponse(job);

        assertNull(r.getEmployerId());
        assertNull(r.getEmployerName());
    }

    @Test
    void toEntity_buildsUnsavedJobOwnedByEmployer() {
        CreateJobRequest req = new CreateJobRequest();
        req.setTitle("Java Dev");
        req.setDescription("Build APIs");
        req.setSkills("Java");
        req.setSalary(new BigDecimal("7000"));
        req.setLocation("Alexandria");
        req.setEmploymentType(EmploymentType.CONTRACT);

        Job job = JobMapper.toEntity(req, employer);

        assertNull(job.getId());
        assertEquals("Java Dev", job.getTitle());
        assertEquals("Build APIs", job.getDescription());
        assertEquals("Java", job.getSkills());
        assertEquals(new BigDecimal("7000"), job.getSalary());
        assertEquals("Alexandria", job.getLocation());
        assertEquals(EmploymentType.CONTRACT, job.getEmploymentType());
        assertSame(employer, job.getEmployer());
    }

    @Test
    void applyUpdate_changesOnlyNonNullFields() {
        Job job = job();
        UpdateJobRequest req = new UpdateJobRequest();
        req.setTitle("Lead Java Dev");
        req.setSalary(new BigDecimal("9000"));

        JobMapper.applyUpdate(job, req);

        assertEquals("Lead Java Dev", job.getTitle());
        assertEquals(new BigDecimal("9000"), job.getSalary());
        // untouched
        assertEquals("Build APIs", job.getDescription());
        assertEquals("Java, Spring", job.getSkills());
        assertEquals("Cairo", job.getLocation());
        assertEquals(EmploymentType.FULL_TIME, job.getEmploymentType());
        assertSame(employer, job.getEmployer());
    }
}
