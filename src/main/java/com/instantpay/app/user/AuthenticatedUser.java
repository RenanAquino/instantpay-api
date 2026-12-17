package com.instantpay.app.user;

import java.util.UUID;

/**
 * Public view of the logged-in user. Other modules receive this type from
 * {@code @AuthenticationPrincipal} instead of depending on the User entity.
 */
public interface AuthenticatedUser {
    UUID getId();
    String getEmail();
}
