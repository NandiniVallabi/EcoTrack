package com.ecotrack.controller;

import java.util.HashMap;
import java.util.Map;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecotrack.entity.User;
import com.ecotrack.service.UserService;

/**
 * REST controller for user authentication operations.
 *
 * This controller handles only HTTP concerns (request mapping, response
 * building, status codes). All business logic is delegated to UserService.
 *
 * Note: @CrossOrigin is removed — CORS is handled globally via CorsConfig.
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * Registers a new user account.
     * POST /api/auth/register
     *
     * @param user validated User entity from request body
     * @return 201 Created with sanitized user data (no password in response)
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody User user) {

        User savedUser = userService.register(user);

        Map<String, Object> userData = buildUserData(savedUser);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Registration Successful");
        response.put("user", userData);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Authenticates a user and returns their profile data.
     * POST /api/auth/login
     *
     * @param request map containing "loginId" (email or mobile) and "password"
     * @return 200 OK with user data on success
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> request) {

        String loginId = request.get("loginId");
        String password = request.get("password");

        User loggedInUser = userService.login(loginId, password);

        Map<String, Object> userData = buildUserData(loggedInUser);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Login Successful");
        response.put("user", userData);

        return ResponseEntity.ok(response);
    }

    /**
     * Changes the password for an existing user.
     * POST /api/auth/change-password
     *
     * WARNING: No OTP or current-password verification. Future improvement needed.
     *
     * @param request map containing "email" and "newPassword"
     * @return 200 OK on success
     */
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(
            @RequestBody Map<String, String> request) {

        String email = request.get("email");
        String newPassword = request.get("newPassword");

        userService.changePassword(email, newPassword);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Password Updated Successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Builds a sanitized user data map — never exposes password or reset tokens.
     */
    private Map<String, Object> buildUserData(User user) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("name", user.getName());
        userData.put("email", user.getEmail());
        userData.put("mobileNumber", user.getMobileNumber());
        return userData;
    }
}