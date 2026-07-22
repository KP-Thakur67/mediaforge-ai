package com.mediaforge.backend.feature.auth.service;

import com.mediaforge.backend.feature.auth.dto.response.UserResponse;

public interface UserService {

    UserResponse getCurrentUser(String email);
}