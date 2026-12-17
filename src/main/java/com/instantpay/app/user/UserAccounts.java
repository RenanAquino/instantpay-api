package com.instantpay.app.user;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * Public API of the user module. Other modules look users up through this
 * interface and never touch UserRepository directly.
 */
public interface UserAccounts {

    Optional<UUID> findIdByEmail(String email);

    /**
     * Loads a user for authentication.
     *
     * @throws RuntimeException if no user has this id
     */
    UserDetails loadUserById(UUID id);
}
