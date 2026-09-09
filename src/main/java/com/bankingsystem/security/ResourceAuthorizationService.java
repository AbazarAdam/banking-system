package com.bankingsystem.security;

import com.bankingsystem.model.Account;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class ResourceAuthorizationService {

    public void requireUserAccess(Authentication authentication, Long userId) {
        if (!isAdmin(authentication) && !authenticatedUserId(authentication).equals(userId)) {
            throw new AccessDeniedException("Access Denied");
        }
    }

    public void requireAccountAccess(Authentication authentication, Account account) {
        requireUserAccess(authentication, account.getUserId());
    }

    public boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())
                        || "ROLE_SUPER_ADMIN".equals(authority.getAuthority()));
    }

    private Long authenticatedUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Access Denied");
        }
        try {
            return Long.valueOf(authentication.getName());
        } catch (NumberFormatException exception) {
            throw new AccessDeniedException("Access Denied");
        }
    }
}
