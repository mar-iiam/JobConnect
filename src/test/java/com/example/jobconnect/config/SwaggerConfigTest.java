package com.example.jobconnect.config;

import com.example.jobconnect.BaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Generates the real OpenAPI document (test profile, full context) and checks that
 * the registration role list comes from the ProfileRegistration beans.
 */
@AutoConfigureMockMvc
class SwaggerConfigTest extends BaseTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void apiDocs_ShouldListOnlySelfRegisterableRoles() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.RegisterRequest.properties.role.enum",
                        contains("EMPLOYER", "JOB_SEEKER")));
    }
}
