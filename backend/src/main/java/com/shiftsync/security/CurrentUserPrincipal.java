package com.shiftsync.security;

import com.shiftsync.role.RoleName;

public record CurrentUserPrincipal(
        Long userId,
        Long businessId,
        String email,
        RoleName role
) {
    public boolean isOwner() {
        return role == RoleName.OWNER;
    }

    public boolean isManagerOrOwner() {
        return role == RoleName.OWNER || role == RoleName.MANAGER;
    }
}
