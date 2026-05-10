package com.gymtracker.controller;

import com.gymtracker.common.Result;
import com.gymtracker.model.dto.request.LoginRequest;
import com.gymtracker.model.dto.request.RefreshTokenRequest;
import com.gymtracker.model.dto.request.RegisterRequest;
import com.gymtracker.model.dto.request.UpdateProfileRequest;
import com.gymtracker.model.dto.response.LoginResponse;
import com.gymtracker.model.dto.response.UserInfoResponse;
import com.gymtracker.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return Result.success(authService.refresh(request.getRefreshToken()));
    }

    @GetMapping("/me")
    public Result<UserInfoResponse> getCurrentUser(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(authService.getCurrentUser(userId));
    }

    @PutMapping("/me")
    public Result<UserInfoResponse> updateProfile(Authentication authentication,
                                                   @RequestBody UpdateProfileRequest request) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(authService.updateProfile(userId, request.getDisplayName(), request.getEmail()));
    }
}
