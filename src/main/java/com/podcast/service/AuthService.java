package com.podcast.service;

import com.podcast.dto.AuthResponse;
import com.podcast.dto.LoginRequest;
import com.podcast.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
    void logout(String token);
}