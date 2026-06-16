package com.utown.utown_backend.controller;

import com.utown.utown_backend.dto.request.LoginRequest;
import com.utown.utown_backend.dto.request.RegisterRequest;
import com.utown.utown_backend.dto.response.ApiResponse;
import com.utown.utown_backend.dto.response.AuthResponse;
import com.utown.utown_backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(
            @RequestHeader(value = "Authorization", required = false) String token) {

        if (token == null || !token.startsWith("Bearer ")) {
            throw new RuntimeException("Authorization header must start with 'Bearer '");
        }

        String refreshToken = token.substring(7);
        return ApiResponse.success(authService.refreshToken(refreshToken));
    }
    @GetMapping("/test")
    public ApiResponse<String> test() {
        return ApiResponse.success("Backend is working! 🎉");
    }

}