package com.vendra.backend.dto.auth;

import com.vendra.backend.dto.user.UserResponse;

public record AuthResponse (
        String token,
        String tokenType,
        UserResponse user
){ }
