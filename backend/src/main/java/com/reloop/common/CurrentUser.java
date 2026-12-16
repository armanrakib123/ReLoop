package com.reloop.common;

import java.util.Set;
import java.util.UUID;

public record CurrentUser(
        UUID userId,
        String email,
        String fullName,
        UUID activeOrganizationId,
        Set<String> activeRoles,
        boolean platformAdmin
) {
    public boolean hasRole(String roleCode) {
        return platformAdmin || (activeRoles != null && activeRoles.contains(roleCode));
    }

    public boolean hasAnyRole(String... roleCodes) {
        if (platformAdmin) return true;
        if (activeRoles == null) return false;
        for (String role : roleCodes) {
            if (activeRoles.contains(role)) return true;
        }
        return false;
    }
}
