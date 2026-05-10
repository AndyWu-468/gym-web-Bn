package com.gymtracker.service;

import com.gymtracker.model.dto.request.LoginRequest;
import com.gymtracker.model.dto.request.RegisterRequest;
import com.gymtracker.model.dto.response.LoginResponse;
import com.gymtracker.model.dto.response.UserInfoResponse;

public interface AuthService {

    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse refresh(String refreshToken);

    UserInfoResponse getCurrentUser(Long userId);

    UserInfoResponse updateProfile(Long userId, String displayName, String email);
}
