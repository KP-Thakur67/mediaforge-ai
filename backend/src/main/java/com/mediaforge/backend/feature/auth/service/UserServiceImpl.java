package com.mediaforge.backend.feature.auth.service.impl;

import com.mediaforge.backend.common.exception.ResourceNotFoundException;
import com.mediaforge.backend.feature.auth.dto.response.UserResponse;
import com.mediaforge.backend.feature.auth.entity.User;
import com.mediaforge.backend.feature.auth.mapper.UserMapper;
import com.mediaforge.backend.feature.auth.repository.UserRepository;
import com.mediaforge.backend.feature.auth.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        return userMapper.toResponse(user);
    }
}