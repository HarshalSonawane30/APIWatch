
package com.apiwatch.service;

import com.apiwatch.dto.RegisterRequest;
import com.apiwatch.dto.LoginRequest;
import com.apiwatch.dto.UserResponse;
import com.apiwatch.entity.User;
import com.apiwatch.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================================
    // 1. REGISTER NEW USER
    // =========================================

    @Transactional
    public UserResponse registerUser(RegisterRequest request) {

        System.out.println("STEP 1: Registration started");

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // Create User object
        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);

        // Hash password using BCrypt
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Set default role and account status
        user.setRole("DEVELOPER");
        user.setIsActive(1);

        System.out.println("STEP 2: Saving user");

        // Save user in Oracle
        User savedUser = userRepository.save(user);

        System.out.println(
                "STEP 3: User saved. ID = " + savedUser.getUserId()
        );

        // Convert Entity into Response DTO
        UserResponse response = new UserResponse(
                savedUser.getUserId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getIsActive(),
                savedUser.getCreatedAt()
        );

        System.out.println("STEP 4: UserResponse created");

        return response;
    }

    // =========================================
    // 2. LOGIN EXISTING USER
    // =========================================

    @Transactional(readOnly = true)
    public UserResponse loginUser(LoginRequest request) {

        System.out.println("LOGIN: Request received");

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Check account status
        if (user.getIsActive() == null
                || user.getIsActive() != 1) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is inactive"
            );
        }

        // Return safe user details
        return new UserResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getIsActive(),
                user.getCreatedAt()
        );
    }

    // =========================================
    // 3. GET ALL USERS
    // =========================================

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getUserId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole(),
                        user.getIsActive(),
                        user.getCreatedAt()
                ))
                .toList();
    }

    // =========================================
    // 4. GET USER BY ID
    // =========================================

    @Transactional(readOnly = true)
    public Optional<UserResponse> getUserById(Long id) {

        return userRepository.findById(id)
                .map(user -> new UserResponse(
                        user.getUserId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole(),
                        user.getIsActive(),
                        user.getCreatedAt()
                ));
    }

    // =========================================
    // 5. GET USER BY EMAIL
    // =========================================

    @Transactional(readOnly = true)
    public Optional<UserResponse> getUserByEmail(String email) {

        return userRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        ).map(user -> new UserResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getIsActive(),
                user.getCreatedAt()
        ));
    }

    // =========================================
    // 6. CHECK EMAIL EXISTS
    // =========================================

    @Transactional(readOnly = true)
    public boolean emailExists(String email) {

        return userRepository.existsByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );
    }
}
