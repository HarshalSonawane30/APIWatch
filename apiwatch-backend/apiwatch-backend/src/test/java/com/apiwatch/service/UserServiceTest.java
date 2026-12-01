package com.apiwatch.service;

import com.apiwatch.dto.RegisterRequest;
import com.apiwatch.dto.UserResponse;
import com.apiwatch.dto.UpdateProfileRequest;
import com.apiwatch.dto.ChangePasswordRequest;
import com.apiwatch.entity.User;
import com.apiwatch.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUserSuccessfully() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("Password@123");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("Password@123"))
                .thenReturn("encoded-password");

        User savedUser = new User();
        savedUser.setUserId(1L);
        savedUser.setFullName("Test User");
        savedUser.setEmail("test@example.com");
        savedUser.setPasswordHash("encoded-password");
        savedUser.setRole("DEVELOPER");
        savedUser.setIsActive(1);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.registerUser(request);

        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("Test User", response.getFullName());
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("Password@123");
    }

    @Test
    void rejectsDuplicateEmailWithoutSavingUser() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("Password123");
        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> userService.registerUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void profileUpdateChangesOnlyTheFullName() {
        User user = new User();
        user.setUserId(4L);
        user.setFullName("Before");
        user.setEmail("owner@example.com");
        user.setRole("ADMIN");
        user.setIsActive(1);
        when(userRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("  After  ");

        UserResponse response = userService.updateMyProfile(
                " Owner@Example.com ", request
        );

        assertEquals("After", response.getFullName());
        assertEquals("owner@example.com", response.getEmail());
        assertEquals("ADMIN", response.getRole());
    }

    @Test
    void passwordChangeRequiresCurrentPasswordAndStoresHash() {
        User user = new User();
        user.setEmail("owner@example.com");
        user.setPasswordHash("old-hash");
        when(userRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(user));
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrong");
        request.setNewPassword("new-password");
        when(passwordEncoder.matches("wrong", "old-hash")).thenReturn(false);

        ResponseStatusException failure = assertThrows(
                ResponseStatusException.class,
                () -> userService.changePassword("owner@example.com", request)
        );
        assertEquals(400, failure.getStatusCode().value());

        request.setCurrentPassword("correct");
        when(passwordEncoder.matches("correct", "old-hash")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");
        userService.changePassword("owner@example.com", request);

        assertEquals("new-hash", user.getPasswordHash());
        verify(userRepository).save(user);
    }
}
