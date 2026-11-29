
package com.apiwatch.controller;

import com.apiwatch.dto.LoginRequest;
import com.apiwatch.dto.AuthResponse;
import com.apiwatch.dto.UserResponse;
import com.apiwatch.security.JwtService;
import com.apiwatch.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class LoginController {

    private final UserService userService;
    private final JwtService jwtService;

    public LoginController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginUser(
            @Valid @RequestBody LoginRequest request) {

        UserResponse response = userService.loginUser(request);

        return ResponseEntity.ok(new AuthResponse(
                jwtService.generateToken(response.getEmail()),
                "Bearer",
                jwtService.getExpirationSeconds(),
                response
        ));
    }
}
