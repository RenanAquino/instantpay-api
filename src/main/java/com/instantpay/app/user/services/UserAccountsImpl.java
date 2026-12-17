package com.instantpay.app.user.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.instantpay.app.user.UserAccounts;
import com.instantpay.app.user.exceptions.UserNotFoundException;
import com.instantpay.app.user.models.User;
import com.instantpay.app.user.repositories.UserRepository;

@Service
public class UserAccountsImpl implements UserAccounts {

    private final UserRepository userRepository;

    public UserAccountsImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UUID> findIdByEmail(String email) {
        return Optional.ofNullable((User) userRepository.findByEmail(email)).map(User::getId);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserById(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException());
    }
}
