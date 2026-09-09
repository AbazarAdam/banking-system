package com.bankingsystem.security;

import com.bankingsystem.model.Account;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResourceAuthorizationServiceTest {

    private final ResourceAuthorizationService authorizationService = new ResourceAuthorizationService();

    @Test
    void userCanAccessOwnUserResource() {
        assertDoesNotThrow(() -> authorizationService.requireUserAccess(user("4", "ROLE_USER"), 4L));
    }

    @Test
    void userCannotAccessAnotherUsersResource() {
        assertThrows(AccessDeniedException.class,
                () -> authorizationService.requireUserAccess(user("4", "ROLE_USER"), 1L));
    }

    @Test
    void adminCanAccessAnotherUsersResource() {
        assertDoesNotThrow(() -> authorizationService.requireUserAccess(user("4", "ROLE_SUPER_ADMIN"), 1L));
    }

    @Test
    void unauthenticatedRequestIsDenied() {
        assertThrows(AccessDeniedException.class,
                () -> authorizationService.requireUserAccess(null, 4L));
    }

    @Test
    void accountAccessUsesAccountOwner() {
        Account account = new Account();
        account.setUserId(4L);

        assertDoesNotThrow(() -> authorizationService.requireAccountAccess(user("4", "ROLE_USER"), account));
        assertThrows(AccessDeniedException.class,
                () -> authorizationService.requireAccountAccess(user("5", "ROLE_USER"), account));
    }

    private Authentication user(String id, String role) {
        return new UsernamePasswordAuthenticationToken(id, null,
                List.of(new SimpleGrantedAuthority(role)));
    }
}
