package com.shiftsync.auth.dto;

import com.shiftsync.role.RoleName;

public record AuthResponse(
        String accessToken,
        long expiresInSeconds,
        Long userId,
        Long businessId,
        String businessName,
        String email,
        String fullName,
        RoleName role
) {
}
