package com.enterprise.order.service;

import com.enterprise.order.dto.AuthRequest;
import com.enterprise.order.dto.AuthResponse;

public interface AuthService {
    AuthResponse login(AuthRequest request);
    AuthResponse refresh(String refreshToken);
}
