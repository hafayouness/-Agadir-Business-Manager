package com.businessmanager.service;

import com.businessmanager.dto.request.LoginRequest;
import com.businessmanager.dto.request.RegisterRequest;
import com.businessmanager.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}