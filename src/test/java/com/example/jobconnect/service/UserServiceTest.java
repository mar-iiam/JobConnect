package com.example.jobconnect.service;


import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.model.entity.Role;
import com.example.jobconnect.model.entity.User;
import com.example.jobconnect.exception.ApiException;
import com.example.jobconnect.repository.jpa.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.jobconnect.mapper.UserMapper;
import com.example.jobconnect.service.profile.EmployerProfileHandler;
import com.example.jobconnect.service.profile.JobSeekerProfileHandler;
import com.example.jobconnect.service.profile.RoleProfileHandlers;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @Spy
    UserMapper userMapper = new UserMapper(new RoleProfileHandlers(
            List.of(new JobSeekerProfileHandler(), new EmployerProfileHandler())));

    @InjectMocks
    UserService userService;

    @Test
    void getCurrentUserProfile_ShouldReturnProfile() {

        Role role = Role.builder()
                .name("JOB_SEEKER")
                .build();

        User user = User.builder()
                .username("ahmed")
                .email("ahmed@test.com")
                .fullName("Ahmed")
                .roles(Set.of(role))
                .build();


        when(userRepository.findByUsername("ahmed"))
                .thenReturn(Optional.of(user));

        var response = userService.getCurrentUserProfile("ahmed");

        assertEquals("Ahmed", response.getFullName());
        assertEquals("ahmed", response.getUsername());
    }

    @Test
    void getCurrentUserProfile_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByUsername("ahmed"))
                .thenReturn(Optional.empty());

        assertThrows(ApiException.class,
                () -> userService.getCurrentUserProfile("ahmed"));
    }

    @Test
    void updateProfile_ShouldUpdateUserSuccessfully() {

        User user = User.builder()
                .username("ahmed")
                .fullName("Old Name")
                .email("old@test.com")
                .build();

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("New Name");

        when(userRepository.findByUsername("ahmed"))
                .thenReturn(Optional.of(user));

        userService.updateProfile("ahmed", request);

        assertEquals("New Name", user.getFullName());

        verify(userRepository).save(user);
    }
}
