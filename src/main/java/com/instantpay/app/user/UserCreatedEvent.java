package com.instantpay.app.user;

import java.util.UUID;

/**
 * Published inside the sign-up transaction, so listeners that write to the
 * database commit or roll back together with the new user.
 */
public record UserCreatedEvent(UUID userId) {
}
