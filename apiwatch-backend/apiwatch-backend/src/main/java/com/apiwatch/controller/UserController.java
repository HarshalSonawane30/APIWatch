
package com.apiwatch.controller;

import com.apiwatch.dto.RegisterRequest;
import com.apiwatch.dto.UserResponse;
import com.apiwatch.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Constructor Injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // =========================================
    // 1. REGISTER NEW USER
    // =========================================

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse response =
                userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =========================================
    // 2. GET ALL USERS
    // =========================================

    @GetMapping({"/all", "/allpages"})
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> users =
                userService.getAllUsers();

        return ResponseEntity.ok(users);
    }

    // =========================================
    // 3. GET USER BY ID
    // =========================================

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================================
    // 4. CHECK EMAIL EXISTS
    // =========================================

    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmail(
            @RequestParam String email) {

        boolean exists = userService.emailExists(email);

        return ResponseEntity.ok(exists);
    }
}
