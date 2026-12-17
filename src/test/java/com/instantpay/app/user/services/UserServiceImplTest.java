package com.instantpay.app.user.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.instantpay.app.user.UserCreatedEvent;
import com.instantpay.app.user.dtos.CreateUserDTO;
import com.instantpay.app.user.dtos.UpdateUserDTO;
import com.instantpay.app.user.dtos.UserDTO;
import com.instantpay.app.user.enums.AccountStatus;
import com.instantpay.app.user.exceptions.ClosedAccountException;
import com.instantpay.app.user.models.User;
import com.instantpay.app.user.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ApplicationEventPublisher events;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldCreateUser() {
        CreateUserDTO data = new CreateUserDTO(
            "user",
            " user@gmail.com ",
            "password123"
        );

        when(userRepository.existsByEmail("user@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        UserDTO result = userService.createUser(data);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("user", savedUser.getName());
        assertEquals("user@gmail.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals(AccountStatus.ACTIVE, savedUser.getAccountStatus());

        verify(events).publishEvent(new UserCreatedEvent(savedUser.getId()));

        assertEquals("user", result.name());
        assertEquals("user@gmail.com", result.email());
    }

    @Test
    void shouldNotCreateUserWithExistingEmail() {
        CreateUserDTO data = new CreateUserDTO(
            "user",
            "user@gmail.com",
            "password123"
        );

        when(userRepository.existsByEmail("user@gmail.com")).thenReturn(true);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> userService.createUser(data)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, events);
    }

    @Test
    void shouldFindUserById() {
        UUID id = UUID.randomUUID();

        User user = new User();
        user.setId(id);
        user.setName("user");
        user.setEmail("user@gmail.com");

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        UserDTO result = userService.findById(id);

        assertEquals(id, result.id());
        assertEquals("user", result.name());
        assertEquals("user@gmail.com", result.email());
        assertEquals(AccountStatus.ACTIVE, result.status());
    }

    @Test
    void shouldUpdateUserName() {
        UUID id = UUID.randomUUID();

        User user = new User();
        user.setId(id);
        user.setName("Old Name");

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        UpdateUserDTO data = new UpdateUserDTO("New Name");

        userService.updateUser(id, data);

        assertEquals("New Name", user.getName());
    }

    @Test
    void shouldNotUpdateClosedUser() {
        UUID id = UUID.randomUUID();

        User user = new User();
        user.setId(id);
        user.setName("user");
        user.setAccountStatus(AccountStatus.CLOSED);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        UpdateUserDTO data = new UpdateUserDTO("New Name");

		assertThrows(
            ClosedAccountException.class,
            () -> userService.updateUser(id, data)
        );

        assertEquals("user", user.getName());
    }

    @Test
    void shouldCloseAccount() {
        UUID id = UUID.randomUUID();

        User user = new User();
        user.setId(id);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        userService.closeAccount(id);

        assertEquals(AccountStatus.CLOSED, user.getAccountStatus());
    }
}