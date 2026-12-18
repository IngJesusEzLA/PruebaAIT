package com.ait.auth.service;

import com.ait.auth.dto.LoginRequest;
import com.ait.auth.dto.TokenResponse;

public interface AuthService {
    TokenResponse autenticar(LoginRequest request) throws Exception;
}
