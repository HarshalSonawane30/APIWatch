
package com.apiwatch.controller;

import com.apiwatch.dto.AuthResponse;
import com.apiwatch.dto.LoginRequest;
import com.apiwatch.dto.UserResponse;
import com.apiwatch.security.JwtService;
import com.apiwatch.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(
            UserService userService,
            JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        // Step 1: Verify email and password
        UserResponse user = userService.loginUser(request);

        // Step 2: Generate JWT
        String token = jwtService.generateToken(user.getEmail());

        // Step 3: Prepare response
        AuthResponse response = new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                user
        );

        return ResponseEntity.ok(response);
    }
}
