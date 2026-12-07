package com.example.jobconnect.controller;

import com.example.jobconnect.controller.ProfileController;
import com.example.jobconnect.dto.response.UserProfileResponse;
import org.springframework.security.core.userdetails.UserDetailsService;
import com.example.jobconnect.service.UserService;
import com.example.jobconnect.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private TokenService tokenService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(username = "john_doe", roles = "USER")
    void getProfile_ShouldReturnProfile() throws Exception {

        UserProfileResponse response = UserProfileResponse.builder()
                .fullName("Mariiam Amr")
                .email("john@gmail.com")
                .username("john_doe")
                .roles(Set.of("JOB_SEEKER"))
                .skills("Java, Spring Boot")
                .experienceLevel("MID")
                .build();

        when(userService.getCurrentUserProfile("john_doe"))
                .thenReturn(response);

        mockMvc.perform(get("/api/profile/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("john_doe"))
                .andExpect(jsonPath("$.fullName").value("Mariiam Amr"))
                .andExpect(jsonPath("$.email").value("john@gmail.com"));
    }
}