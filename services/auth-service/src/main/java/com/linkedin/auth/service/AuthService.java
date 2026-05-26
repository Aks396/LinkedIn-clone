package com.linkedin.auth.service;

import com.linkedin.common.dto.JwtResponseDTO;
import com.linkedin.common.dto.LoginRequestDTO;
import com.linkedin.common.dto.SignupRequestDTO;

public interface AuthService {
    JwtResponseDTO register(SignupRequestDTO request);
    JwtResponseDTO login(LoginRequestDTO request);
    JwtResponseDTO refresh(String refreshToken);
}
