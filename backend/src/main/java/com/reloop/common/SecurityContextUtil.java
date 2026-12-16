package com.reloop.common;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public final class SecurityContextUtil {

    private SecurityContextUtil() {}

    public static CurrentUser requireCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CurrentUser user)) {
            throw new TenantAccessDeniedException("Authentication required");
        }
        return user;
    }

    public static UUID requireActiveOrganizationId() {
        CurrentUser user = requireCurrentUser();
        if (user.activeOrganizationId() == null) {
            throw new TenantAccessDeniedException("No active organization selected in current session");
        }
        return user.activeOrganizationId();
    }

    public static void assertOrganizationAccess(UUID targetOrgId) {
        CurrentUser user = requireCurrentUser();
        if (user.platformAdmin()) return;
        if (user.activeOrganizationId() == null || !user.activeOrganizationId().equals(targetOrgId)) {
            throw new TenantAccessDeniedException("Cross-tenant access denied for organization " + targetOrgId);
        }
    }
}
