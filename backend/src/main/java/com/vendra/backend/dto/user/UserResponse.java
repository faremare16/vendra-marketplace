package com.vendra.backend.dto.user;

import java.time.LocalDateTime;
import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        String city,
        String country,
        String avatarUrl,
        boolean enabled,
        Set<String> roles,
        LocalDateTime createdAt
) {}
