package com.example.jobconnect.service;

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
    private final UserMapper userMapper;

    public UserProfileResponse getCurrentUserProfile(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        return userMapper.toProfileResponse(user);
    }

    @Transactional
    public void updateProfile(String username, UpdateProfileRequest request) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        userMapper.applyUpdate(user, request);

        userRepository.save(user);
    }
}
