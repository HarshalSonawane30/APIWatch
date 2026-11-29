package com.apiwatch.service;

import com.apiwatch.dto.RegisterRequest;
import com.apiwatch.dto.UserResponse;
import com.apiwatch.entity.User;
import com.apiwatch.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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
}
