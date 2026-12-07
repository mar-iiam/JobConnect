package com.example.jobconnect.controller;

import com.example.jobconnect.config.SecurityConfig;
import com.example.jobconnect.controller.JobController;
import com.example.jobconnect.dto.request.CreateJobRequest;
import com.example.jobconnect.dto.request.JobSearchCriteria;
import com.example.jobconnect.dto.response.JobResponse;
import com.example.jobconnect.dto.response.PageResponseDto;
import com.example.jobconnect.dto.request.UpdateJobRequest;
import com.example.jobconnect.model.entity.EmploymentType;
import com.example.jobconnect.exception.JobNotFoundException;
import com.example.jobconnect.security.CustomUserDetailsService;
import com.example.jobconnect.service.JobService;
import com.example.jobconnect.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web-layer integration tests: real MVC stack, real SecurityConfig,
 * real GlobalExceptionHandler, real Jackson + Bean Validation. Only JobService is mocked.
 */
@WebMvcTest(JobController.class)
@Import(SecurityConfig.class)
class JobControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    JobService jobService;

    // needed by the real JwtAuthenticationFilter
    @MockitoBean
    JwtUtil jwtUtil;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    private static final String EMPLOYER = "employer1";

    private CreateJobRequest validCreateRequest() {
        CreateJobRequest r = new CreateJobRequest();
        r.setTitle("Java Dev");
        r.setDescription("Build APIs");
        r.setSkills("Java, Spring");
        r.setSalary(new BigDecimal("5000"));
        r.setLocation("Cairo");
        r.setEmploymentType(EmploymentType.FULL_TIME);
        return r;
    }

    private JobResponse jobResponse() {
        JobResponse r = new JobResponse();
        r.setId(1L);
        r.setTitle("Java Dev");
        r.setDescription("Build APIs");
        r.setSkills("Java, Spring");
        r.setSalary(new BigDecimal("5000"));
        r.setLocation("Cairo");
        r.setEmploymentType(EmploymentType.FULL_TIME);
        r.setEmployerId(3L);
        return r;
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("POST /api/jobs")
    class CreateJob {

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn201WithCreatedJob() throws Exception {
            when(jobService.createJob(any(CreateJobRequest.class), eq(EMPLOYER))).thenReturn(jobResponse());

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validCreateRequest())))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.title").value("Java Dev"))
                    .andExpect(jsonPath("$.employmentType").value("FULL_TIME"))
                    .andExpect(jsonPath("$.employerId").value(3));

            verify(jobService).createJob(any(CreateJobRequest.class), eq(EMPLOYER));
        }

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn400WithFieldErrors_WhenBodyInvalid() throws Exception {
            CreateJobRequest invalid = validCreateRequest();
            invalid.setTitle("");
            invalid.setSalary(new BigDecimal("-10"));

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_001"))
                    .andExpect(jsonPath("$.data.title").value("Title is required"))
                    .andExpect(jsonPath("$.data.salary").value("Salary cannot be negative"));

            verifyNoInteractions(jobService);
        }

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn400_WhenEmploymentTypeUnknown() throws Exception {
            String body = """
                    {"title":"Java Dev","description":"d","skills":"s","salary":10,
                     "location":"Cairo","employmentType":"FREELANCE"}
                    """;

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_002"));

            verifyNoInteractions(jobService);
        }

        @Test
        @WithMockUser(username = "seeker")
        void shouldReturn403_WhenServiceDeniesAccess() throws Exception {
            when(jobService.createJob(any(), eq("seeker")))
                    .thenThrow(new AccessDeniedException("Only employers can manage jobs"));

            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validCreateRequest())))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.errorCode").value("AUTH_003"));
        }

        @Test
        void shouldReject_WhenNotAuthenticated() throws Exception {
            mockMvc.perform(post("/api/jobs")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validCreateRequest())))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.errorCode").value("AUTH_005"));

            verifyNoInteractions(jobService);
        }
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("PUT /api/jobs/{id}")
    class UpdateJob {

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn200WithUpdatedJob() throws Exception {
            JobResponse updated = jobResponse();
            updated.setTitle("Senior Java Dev");
            when(jobService.updateJob(eq(1L), any(UpdateJobRequest.class), eq(EMPLOYER))).thenReturn(updated);

            mockMvc.perform(put("/api/jobs/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"Senior Java Dev\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Senior Java Dev"));
        }

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn404_WhenJobNotFound() throws Exception {
            when(jobService.updateJob(eq(99L), any(), eq(EMPLOYER))).thenThrow(new JobNotFoundException(99L));

            mockMvc.perform(put("/api/jobs/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"x\"}"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.statusCode").value(404))
                    .andExpect(jsonPath("$.errorCode").value("JOB_001"))
                    .andExpect(jsonPath("$.message").value("Job with id 99 was not found"));
        }

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn403_WhenNotOwner() throws Exception {
            when(jobService.updateJob(eq(1L), any(), eq(EMPLOYER)))
                    .thenThrow(new AccessDeniedException("You are not allowed to update this job"));

            mockMvc.perform(put("/api/jobs/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"x\"}"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.errorCode").value("AUTH_003"));
        }

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn400_WhenIdNotNumeric() throws Exception {
            mockMvc.perform(put("/api/jobs/abc")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"x\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_003"))
                    .andExpect(jsonPath("$.message").value("Invalid value for parameter 'jobId'"));

            verifyNoInteractions(jobService);
        }
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("DELETE /api/jobs/{id}")
    class DeleteJob {

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn204() throws Exception {
            mockMvc.perform(delete("/api/jobs/1"))
                    .andExpect(status().isNoContent());

            verify(jobService).deleteJob(1L, EMPLOYER);
        }

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn404_WhenJobNotFound() throws Exception {
            doThrow(new JobNotFoundException(99L)).when(jobService).deleteJob(99L, EMPLOYER);

            mockMvc.perform(delete("/api/jobs/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.errorCode").value("JOB_001"));
        }

        @Test
        @WithMockUser(username = EMPLOYER)
        void shouldReturn403_WhenNotOwner() throws Exception {
            doThrow(new AccessDeniedException("nope")).when(jobService).deleteJob(1L, EMPLOYER);

            mockMvc.perform(delete("/api/jobs/1"))
                    .andExpect(status().isForbidden());
        }
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("GET /api/jobs/search")
    class SearchJobs {

        @Test
        @WithMockUser
        void shouldReturnPage_AndPassParamsToService() throws Exception {
            JobResponse dto = new JobResponse();
            dto.setId(1L);
            dto.setTitle("Java Dev");
            PageResponseDto<JobResponse> page =
                    new PageResponseDto<>(List.of(dto), 1, 5, 6, 2, false, true);

            when(jobService.searchJobs(JobSearchCriteria.of("Java", "Cairo",
                    new BigDecimal("1000"), new BigDecimal("9000"), 1, 5, "salary", "desc")))
                    .thenReturn(page);

            mockMvc.perform(get("/api/jobs/search")
                            .param("title", "Java")
                            .param("location", "Cairo")
                            .param("minSalary", "1000")
                            .param("maxSalary", "9000")
                            .param("page", "1")
                            .param("size", "5")
                            .param("sortBy", "salary")
                            .param("direction", "desc"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(1))
                    .andExpect(jsonPath("$.content[0].title").value("Java Dev"))
                    .andExpect(jsonPath("$.page").value(1))
                    .andExpect(jsonPath("$.size").value(5))
                    .andExpect(jsonPath("$.totalElements").value(6))
                    .andExpect(jsonPath("$.totalPages").value(2))
                    .andExpect(jsonPath("$.last").value(true));
        }

        @Test
        @WithMockUser
        void shouldUseDefaults_WhenNoParamsGiven() throws Exception {
            JobSearchCriteria defaults = new JobSearchCriteria(
                    null, null, null, null, 0, 10, "id", Sort.Direction.ASC);

            when(jobService.searchJobs(defaults))
                    .thenReturn(new PageResponseDto<>(List.of(), 0, 10, 0, 0, true, true));

            mockMvc.perform(get("/api/jobs/search"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isEmpty());

            verify(jobService).searchJobs(defaults);
        }

        @Test
        @WithMockUser
        void shouldReturn400WithError_WhenParamsInvalid() throws Exception {
            mockMvc.perform(get("/api/jobs/search").param("sortBy", "password"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_004"))
                    .andExpect(jsonPath("$.message").value("sortBy must be one of: id, title, location, salary"));

            verifyNoInteractions(jobService);
        }

        @Test
        @WithMockUser
        void shouldReturn400_WhenPageSizeTooLarge() throws Exception {
            mockMvc.perform(get("/api/jobs/search").param("size", "500"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_004"))
                    .andExpect(jsonPath("$.message").value("Page size must be between 1 and 100"));

            verifyNoInteractions(jobService);
        }

        @Test
        @WithMockUser
        void shouldReturn400_WhenSalaryNotNumeric() throws Exception {
            mockMvc.perform(get("/api/jobs/search").param("minSalary", "lots"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_003"));

            verifyNoInteractions(jobService);
        }

        @Test
        void shouldReject_WhenNotAuthenticated() throws Exception {
            mockMvc.perform(get("/api/jobs/search"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.errorCode").value("AUTH_005"));
        }
    }

    // ---------------------------------------------------------------
    @Nested
    @DisplayName("GET /api/jobs/employer/{id}/count")
    class CountJobs {

        @Test
        @WithMockUser
        void shouldReturnCount() throws Exception {
            when(jobService.countJobsByEmployer(3L)).thenReturn(4L);

            mockMvc.perform(get("/api/jobs/employer/3/count"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("4"));
        }

        @Test
        @WithMockUser
        void shouldReturn400_WhenIdInvalid() throws Exception {
            when(jobService.countJobsByEmployer(0L))
                    .thenThrow(new IllegalArgumentException("Employer ID must be positive"));

            mockMvc.perform(get("/api/jobs/employer/0/count"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_004"))
                    .andExpect(jsonPath("$.message").value("Employer ID must be positive"));
        }
    }
}
