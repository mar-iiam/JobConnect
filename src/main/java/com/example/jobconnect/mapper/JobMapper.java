package com.example.jobconnect.mapper;

import com.example.jobconnect.dto.request.CreateJobRequest;
import com.example.jobconnect.dto.request.UpdateJobRequest;
import com.example.jobconnect.dto.response.JobResponse;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.Job;

/**
 * All conversions between {@link Job} entities and the job DTOs.
 */
public final class JobMapper {

    private JobMapper() {
    }

    /** Builds a new (unsaved) Job from a create request, owned by the given employer. */
    public static Job toEntity(CreateJobRequest request, Employer employer) {
        Job job = new Job(
                request.getTitle(),
                request.getDescription(),
                request.getSkills(),
                request.getSalary(),
                request.getLocation(),
                request.getEmploymentType()
        );
        job.setEmployer(employer);
        return job;
    }

    /** Partial update: copies only the fields that were sent (non-null) onto the job. */
    public static void applyUpdate(Job job, UpdateJobRequest request) {
        if (request.getTitle() != null) {
            job.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            job.setDescription(request.getDescription());
        }
        if (request.getSkills() != null) {
            job.setSkills(request.getSkills());
        }
        if (request.getSalary() != null) {
            job.setSalary(request.getSalary());
        }
        if (request.getLocation() != null) {
            job.setLocation(request.getLocation());
        }
        if (request.getEmploymentType() != null) {
            job.setEmploymentType(request.getEmploymentType());
        }
    }

    /** Response used by create, update and search. */
    public static JobResponse toJobResponse(Job job) {
        JobResponse response = new JobResponse();
        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setDescription(job.getDescription());
        response.setSkills(job.getSkills());
        response.setSalary(job.getSalary());
        response.setLocation(job.getLocation());
        response.setEmploymentType(job.getEmploymentType());

        Employer employer = job.getEmployer();
        if (employer != null) {
            response.setEmployerId(employer.getId());
            response.setEmployerName(employer.getCompanyName());
        }
        return response;
    }
}
