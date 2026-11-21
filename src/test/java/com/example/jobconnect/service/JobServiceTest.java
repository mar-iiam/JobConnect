package com.example.jobconnect.service;

import com.example.jobconnect.dto.request.CreateJobRequest;
import com.example.jobconnect.dto.response.JobResponse;
import com.example.jobconnect.dto.response.PageResponseDto;
import com.example.jobconnect.dto.request.UpdateJobRequest;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.EmploymentType;
import com.example.jobconnect.model.entity.Job;
import com.example.jobconnect.model.entity.User;
import com.example.jobconnect.exception.ApiException;
import com.example.jobconnect.exception.JobNotFoundException;
import com.example.jobconnect.repository.jpa.JobRepository;
import com.example.jobconnect.repository.jpa.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    JobRepository jobRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    AuditService auditService;

    @InjectMocks
    JobService jobService;

    private Employer employer;
    private User employerUser;

    @BeforeEach
    void setUp() {
        employer = Employer.builder().id(1L).companyName("Acme").build();
        employerUser = User.builder().username("employer1").employer(employer).build();
    }

    private Job existingJob(Employer owner) {
        Job job = new Job("Java Dev", "Build APIs", "Java", new BigDecimal("5000"),
                "Cairo", EmploymentType.FULL_TIME);
        job.setId(10L);
        job.setEmployer(owner);
        return job;
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("createJob")
    class CreateJob {

        private CreateJobRequest request() {
            CreateJobRequest r = new CreateJobRequest();
            r.setTitle("Java Dev");
            r.setDescription("Build APIs");
            r.setSkills("Java, Spring");
            r.setSalary(new BigDecimal("5000"));
            r.setLocation("Cairo");
            r.setEmploymentType(EmploymentType.FULL_TIME);
            return r;
        }

        @Test
        void shouldSaveJobLinkedToEmployerAndReturnResponse() {
            when(userRepository.findByUsername("employer1")).thenReturn(Optional.of(employerUser));
            when(jobRepository.save(any(Job.class))).thenAnswer(inv -> {
                Job j = inv.getArgument(0);
                j.setId(100L);
                return j;
            });

            JobResponse response = jobService.createJob(request(), "employer1");

            ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);
            verify(jobRepository).save(captor.capture());
            assertSame(employer, captor.getValue().getEmployer());
            verify(auditService).logJobCreated(captor.getValue(), "employer1");

            assertEquals(100L, response.getId());
            assertEquals("Java Dev", response.getTitle());
            assertEquals("Build APIs", response.getDescription());
            assertEquals("Java, Spring", response.getSkills());
            assertEquals(new BigDecimal("5000"), response.getSalary());
            assertEquals("Cairo", response.getLocation());
            assertEquals(EmploymentType.FULL_TIME, response.getEmploymentType());
            assertEquals(1L, response.getEmployerId());
        }

        @Test
        void shouldThrow404_WhenUserNotFound() {
            when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

            ApiException ex = assertThrows(ApiException.class,
                    () -> jobService.createJob(request(), "ghost"));

            assertEquals(404, ex.getStatusCode());
            assertEquals("USER_404", ex.getErrorCode());
            assertEquals("User not found", ex.getMessage());
            verify(jobRepository, never()).save(any());
            verifyNoInteractions(auditService);
        }

        @Test
        void shouldThrowAccessDenied_WhenUserIsNotEmployer() {
            User seeker = User.builder().username("seeker").build();
            when(userRepository.findByUsername("seeker")).thenReturn(Optional.of(seeker));

            assertThrows(AccessDeniedException.class,
                    () -> jobService.createJob(request(), "seeker"));
            verify(jobRepository, never()).save(any());
        }
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("updateJob")
    class UpdateJob {

        @Test
        void shouldUpdateOnlyProvidedFields() {
            Job job = existingJob(employer);
            when(userRepository.findByUsername("employer1")).thenReturn(Optional.of(employerUser));
            when(jobRepository.findWithEmployerById(10L)).thenReturn(Optional.of(job));
            when(jobRepository.save(job)).thenReturn(job);

            UpdateJobRequest request = new UpdateJobRequest();
            request.setTitle("Senior Java Dev");
            request.setSalary(new BigDecimal("9000"));
            request.setEmploymentType(EmploymentType.CONTRACT);

            JobResponse response = jobService.updateJob(10L, request, "employer1");

            assertEquals("Senior Java Dev", response.getTitle());
            assertEquals(new BigDecimal("9000"), response.getSalary());
            assertEquals(EmploymentType.CONTRACT, response.getEmploymentType());
            // untouched fields keep their old values
            assertEquals("Build APIs", response.getDescription());
            assertEquals("Java", response.getSkills());
            assertEquals("Cairo", response.getLocation());
            verify(jobRepository).save(job);
            verifyNoInteractions(auditService); // updates are not audited
        }

        @Test
        void shouldThrowJobNotFound_WhenJobMissing() {
            when(userRepository.findByUsername("employer1")).thenReturn(Optional.of(employerUser));
            when(jobRepository.findWithEmployerById(99L)).thenReturn(Optional.empty());

            JobNotFoundException ex = assertThrows(JobNotFoundException.class,
                    () -> jobService.updateJob(99L, new UpdateJobRequest(), "employer1"));

            assertEquals(404, ex.getStatusCode());
            assertEquals("JOB_001", ex.getErrorCode());
            assertEquals("Job with id 99 was not found", ex.getMessage());
            verify(jobRepository, never()).save(any());
        }

        @Test
        void shouldThrowAccessDenied_WhenEmployerDoesNotOwnJob() {
            Employer other = Employer.builder().id(2L).build();
            when(userRepository.findByUsername("employer1")).thenReturn(Optional.of(employerUser));
            when(jobRepository.findWithEmployerById(10L)).thenReturn(Optional.of(existingJob(other)));

            assertThrows(AccessDeniedException.class,
                    () -> jobService.updateJob(10L, new UpdateJobRequest(), "employer1"));
            verify(jobRepository, never()).save(any());
        }

        @Test
        void shouldThrowAccessDenied_WhenJobHasNoEmployer() {
            when(userRepository.findByUsername("employer1")).thenReturn(Optional.of(employerUser));
            when(jobRepository.findWithEmployerById(10L)).thenReturn(Optional.of(existingJob(null)));

            assertThrows(AccessDeniedException.class,
                    () -> jobService.updateJob(10L, new UpdateJobRequest(), "employer1"));
        }
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("deleteJob")
    class DeleteJob {

        @Test
        void shouldDeleteJob_WhenOwnedByEmployer() {
            Job job = existingJob(employer);
            when(userRepository.findByUsername("employer1")).thenReturn(Optional.of(employerUser));
            when(jobRepository.findById(10L)).thenReturn(Optional.of(job));

            jobService.deleteJob(10L, "employer1");

            verify(jobRepository).delete(job);
            verify(auditService).logJobDeleted(job, "employer1");
        }

        @Test
        void shouldThrowJobNotFound_WhenJobMissing() {
            when(userRepository.findByUsername("employer1")).thenReturn(Optional.of(employerUser));
            when(jobRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(JobNotFoundException.class,
                    () -> jobService.deleteJob(99L, "employer1"));
            verify(jobRepository, never()).delete(any());
        }

        @Test
        void shouldThrowAccessDenied_WhenEmployerDoesNotOwnJob() {
            Employer other = Employer.builder().id(2L).build();
            when(userRepository.findByUsername("employer1")).thenReturn(Optional.of(employerUser));
            when(jobRepository.findById(10L)).thenReturn(Optional.of(existingJob(other)));

            assertThrows(AccessDeniedException.class,
                    () -> jobService.deleteJob(10L, "employer1"));
            verify(jobRepository, never()).delete(any());
            verifyNoInteractions(auditService);
        }
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("searchJobs")
    class SearchJobs {

        @Test
        void shouldReturnMappedPage_AndNormalizeFilters() {
            Job job = existingJob(employer);
            Page<Job> page = new PageImpl<>(List.of(job), PageRequest.of(0, 10), 1);
            when(jobRepository.searchJobs(eq("Java"), isNull(), any(), any(), any(Pageable.class)))
                    .thenReturn(page);

            PageResponseDto<JobResponse> result = jobService.searchJobs(
                    "  Java  ", "   ", null, null, 0, 10, null, null);

            assertEquals(1, result.getContent().size());
            JobResponse dto = result.getContent().get(0);
            assertEquals(10L, dto.getId());
            assertEquals("Java Dev", dto.getTitle());
            assertEquals(1L, dto.getEmployerId());
            assertEquals("Acme", dto.getEmployerName());
            assertEquals(0, result.getPage());
            assertEquals(10, result.getSize());
            assertEquals(1, result.getTotalElements());
            assertEquals(1, result.getTotalPages());
            assertTrue(result.isFirst());
            assertTrue(result.isLast());
        }

        @Test
        void shouldBuildPageableWithRequestedSort() {
            when(jobRepository.searchJobs(any(), any(), any(), any(), any(Pageable.class)))
                    .thenReturn(Page.empty());

            jobService.searchJobs(null, null, new BigDecimal("1000"), new BigDecimal("8000"),
                    2, 5, " Salary ", "DESC");

            ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
            verify(jobRepository).searchJobs(isNull(), isNull(),
                    eq(new BigDecimal("1000")), eq(new BigDecimal("8000")), captor.capture());

            Pageable pageable = captor.getValue();
            assertEquals(2, pageable.getPageNumber());
            assertEquals(5, pageable.getPageSize());
            assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("salary").getDirection());
        }

        @Test
        void shouldDefaultToIdAscending_WhenSortNotGiven() {
            when(jobRepository.searchJobs(any(), any(), any(), any(), any(Pageable.class)))
                    .thenReturn(Page.empty());

            jobService.searchJobs(null, null, null, null, 0, 10, "", " ");

            ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
            verify(jobRepository).searchJobs(any(), any(), any(), any(), captor.capture());
            assertEquals(Sort.Direction.ASC, captor.getValue().getSort().getOrderFor("id").getDirection());
        }

        @Test
        void shouldRejectNegativePage() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> jobService.searchJobs(null, null, null, null, -1, 10, "id", "asc"));
            assertEquals("Page must be zero or greater", ex.getMessage());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 101})
        void shouldRejectInvalidPageSize(int size) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> jobService.searchJobs(null, null, null, null, 0, size, "id", "asc"));
            assertEquals("Page size must be between 1 and 100", ex.getMessage());
        }

        @Test
        void shouldRejectNegativeMinSalary() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> jobService.searchJobs(null, null, new BigDecimal("-1"), null, 0, 10, "id", "asc"));
            assertEquals("Minimum salary cannot be negative", ex.getMessage());
        }

        @Test
        void shouldRejectNegativeMaxSalary() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> jobService.searchJobs(null, null, null, new BigDecimal("-1"), 0, 10, "id", "asc"));
            assertEquals("Maximum salary cannot be negative", ex.getMessage());
        }

        @Test
        void shouldRejectMinSalaryGreaterThanMax() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> jobService.searchJobs(null, null, new BigDecimal("9000"), new BigDecimal("1000"),
                            0, 10, "id", "asc"));
            assertEquals("Minimum salary cannot exceed maximum salary", ex.getMessage());
        }

        @Test
        void shouldRejectUnknownSortField() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> jobService.searchJobs(null, null, null, null, 0, 10, "password", "asc"));
            assertEquals("sortBy must be one of: id, title, location, salary", ex.getMessage());
        }

        @Test
        void shouldRejectInvalidDirection() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> jobService.searchJobs(null, null, null, null, 0, 10, "id", "sideways"));
            assertEquals("Direction must be asc or desc", ex.getMessage());
            verifyNoInteractions(jobRepository);
        }
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("countJobsByEmployer")
    class CountJobsByEmployer {

        @Test
        void shouldReturnCountFromRepository() {
            when(jobRepository.countJobsByEmployer(1L)).thenReturn(7L);

            assertEquals(7L, jobService.countJobsByEmployer(1L));
        }

        @ParameterizedTest
        @ValueSource(longs = {0L, -5L})
        void shouldRejectNonPositiveId(long id) {
            assertThrows(IllegalArgumentException.class, () -> jobService.countJobsByEmployer(id));
            verifyNoInteractions(jobRepository);
        }

        @Test
        void shouldRejectNullId() {
            assertThrows(IllegalArgumentException.class, () -> jobService.countJobsByEmployer(null));
        }
    }
}
