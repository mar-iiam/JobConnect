package com.example.jobconnect.service;

import com.example.jobconnect.dto.request.CreateJobRequest;
import com.example.jobconnect.dto.request.JobSearchCriteria;
import com.example.jobconnect.dto.request.UpdateJobRequest;
import com.example.jobconnect.dto.response.JobResponse;
import com.example.jobconnect.dto.response.PageResponseDto;
import com.example.jobconnect.event.JobCreatedEvent;
import com.example.jobconnect.event.JobDeletedEvent;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.Job;
import com.example.jobconnect.exception.JobNotFoundException;
import com.example.jobconnect.exception.UserNotFoundException;
import com.example.jobconnect.mapper.JobMapper;
import com.example.jobconnect.repository.jpa.JobRepository;
import com.example.jobconnect.repository.jpa.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // default for reads; write methods override below
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher events;

    @Transactional
    public JobResponse createJob(
            CreateJobRequest request,
            String username) {

        Employer employer = getEmployer(username);

        Job job = JobMapper.toEntity(request, employer);

        Job savedJob = jobRepository.save(job);

        events.publishEvent(JobCreatedEvent.of(savedJob, username));

        return JobMapper.toJobResponse(savedJob);
    }

    @Transactional
    public JobResponse updateJob(
            Long jobId,
            UpdateJobRequest request,
            String username) {

        Employer employer = getEmployer(username);

        Job job = jobRepository.findWithEmployerById(jobId)
                .orElseThrow(() -> new JobNotFoundException(jobId));

        checkOwnership(job, employer, "update");

        // Partial update: only change the fields that were sent
        JobMapper.applyUpdate(job, request);

        Job updatedJob = jobRepository.save(job);

        return JobMapper.toJobResponse(updatedJob);
    }

    @Transactional
    public void deleteJob(
            Long jobId,
            String username) {

        Employer employer = getEmployer(username);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new JobNotFoundException(jobId));

        checkOwnership(job, employer, "delete");

        jobRepository.delete(job);

        events.publishEvent(JobDeletedEvent.of(job, username));
    }

    /**
     * Runs a search. The criteria are already validated and normalized
     * (see {@link JobSearchCriteria#of}), so this only queries and maps.
     */
    public PageResponseDto<JobResponse> searchJobs(JobSearchCriteria criteria) {

        Page<Job> jobs = jobRepository.searchJobs(
                criteria.title(),
                criteria.location(),
                criteria.minSalary(),
                criteria.maxSalary(),
                criteria.toPageable()
        );

        return PageResponseDto.from(jobs.map(JobMapper::toJobResponse));
    }

    public Long countJobsByEmployer(Long employerId) {
        if (employerId == null || employerId <= 0) {
            throw new IllegalArgumentException(
                    "Employer ID must be positive"
            );
        }

        return jobRepository.countJobsByEmployer(employerId);
    }

    // ---------- helpers ----------

    private Employer getEmployer(String username) {
        Employer employer = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new)
                .getEmployer();

        if (employer == null) {
            throw new AccessDeniedException("Only employers can manage jobs");
        }

        return employer;
    }

    private void checkOwnership(Job job, Employer employer, String action) {
        if (job.getEmployer() == null
                || !job.getEmployer().getId().equals(employer.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to " + action + " this job"
            );
        }
    }
}