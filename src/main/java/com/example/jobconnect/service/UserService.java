package com.example.jobconnect.service;

import com.example.jobconnect.dto.response.ApiResponse;
import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.dto.response.UserProfileResponse;
import com.example.jobconnect.model.entity.User;
import com.example.jobconnect.exception.UserNotFoundException;
import com.example.jobconnect.mapper.UserMapper;
import com.example.jobconnect.repository.jpa.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // default for reads; write methods override below
public class UserService {

    private final UserRepository userRepository;

    public UserProfileResponse getCurrentUserProfile(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        return UserMapper.toProfileResponse(user);
    }

    @Transactional
    public ApiResponse<Void> updateProfile(String username, UpdateProfileRequest request) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        UserMapper.applyUpdate(user, request);

        userRepository.save(user);

        return ApiResponse.<Void>builder()
                .statusCode(200)
                .message("Profile updated successfully")
                .build();
    }
}
