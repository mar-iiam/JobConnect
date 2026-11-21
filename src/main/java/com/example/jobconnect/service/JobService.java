package com.example.jobconnect.service;

import com.example.jobconnect.dto.request.CreateJobRequest;
import com.example.jobconnect.dto.request.UpdateJobRequest;
import com.example.jobconnect.dto.response.JobResponse;
import com.example.jobconnect.dto.response.PageResponseDto;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.Job;
import com.example.jobconnect.exception.JobNotFoundException;
import com.example.jobconnect.exception.UserNotFoundException;
import com.example.jobconnect.mapper.JobMapper;
import com.example.jobconnect.repository.jpa.JobRepository;
import com.example.jobconnect.repository.jpa.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // default for reads; write methods override below
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "title", "location", "salary");

    @Transactional
    public JobResponse createJob(
            CreateJobRequest request,
            String username) {

        Employer employer = getEmployer(username);

        Job job = JobMapper.toEntity(request, employer);

        Job savedJob = jobRepository.save(job);

        auditService.logJobCreated(savedJob, username);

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

        if (job.getEmployer() == null
                || !job.getEmployer().getId().equals(employer.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to update this job"
            );
        }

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

        if (job.getEmployer() == null
                || !job.getEmployer().getId().equals(employer.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to delete this job"
            );
        }

        jobRepository.delete(job);

        auditService.logJobDeleted(job, username);
    }

    public PageResponseDto<JobResponse> searchJobs(
            String title,
            String location,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be zero or greater"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (minSalary != null && minSalary.signum() < 0) {
            throw new IllegalArgumentException(
                    "Minimum salary cannot be negative"
            );
        }

        if (maxSalary != null && maxSalary.signum() < 0) {
            throw new IllegalArgumentException(
                    "Maximum salary cannot be negative"
            );
        }

        if (minSalary != null
                && maxSalary != null
                && minSalary.compareTo(maxSalary) > 0) {
            throw new IllegalArgumentException(
                    "Minimum salary cannot exceed maximum salary"
            );
        }

        title = normalize(title);
        location = normalize(location);

        String field = sortBy == null || sortBy.isBlank()
                ? "id"
                : sortBy.trim().toLowerCase(Locale.ROOT);

        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            throw new IllegalArgumentException(
                    "sortBy must be one of: id, title, location, salary"
            );
        }

        String order = direction == null || direction.isBlank()
                ? "asc"
                : direction.trim().toLowerCase(Locale.ROOT);

        Sort.Direction sortDirection;

        if ("asc".equals(order)) {
            sortDirection = Sort.Direction.ASC;
        } else if ("desc".equals(order)) {
            sortDirection = Sort.Direction.DESC;
        } else {
            throw new IllegalArgumentException(
                    "Direction must be asc or desc"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, field)
        );

        Page<Job> jobs = jobRepository.searchJobs(
                title,
                location,
                minSalary,
                maxSalary,
                pageable
        );

        Page<JobResponse> dtoPage =
                jobs.map(JobMapper::toJobResponse);

        return PageResponseDto.from(dtoPage);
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

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}