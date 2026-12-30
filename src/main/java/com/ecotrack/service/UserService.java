package com.ecotrack.service;

import com.ecotrack.entity.User;
import com.ecotrack.exception.DuplicateResourceException;
import com.ecotrack.exception.ResourceNotFoundException;
import com.ecotrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service layer for user authentication operations.
 *
 * Extracted from AuthController to follow Single Responsibility Principle.
 * Controllers should only handle HTTP concerns; business logic belongs here.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Registers a new user after validating uniqueness of email and mobile number.
     *
     * @param user the User entity from the request body (password is plain-text here)
     * @return the saved User entity with hashed password
     * @throws DuplicateResourceException if email or mobile number already exists
     */
    @Transactional
    public User register(User user) {

        log.info("Attempting registration for email: {}", user.getEmail());

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            log.warn("Registration failed — email already exists: {}", user.getEmail());
            throw new DuplicateResourceException("Email Address already exists");
        }

        if (userRepository.findByMobileNumber(user.getMobileNumber()).isPresent()) {
            log.warn("Registration failed — mobile already exists: {}", user.getMobileNumber());
            throw new DuplicateResourceException("Mobile Number already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User saved = userRepository.save(user);

        log.info("Registration successful for user ID: {}", saved.getId());

        return saved;
    }

    /**
     * Authenticates a user by email or mobile number with BCrypt password verification.
     *
     * @param loginId the email or mobile number provided by the user
     * @param password the plain-text password to verify
     * @return the authenticated User entity
     * @throws IllegalArgumentException  if loginId or password is blank
     * @throws ResourceNotFoundException if credentials are invalid
     */
    public User login(String loginId, String password) {

        if (loginId == null || loginId.trim().isEmpty()) {
            throw new IllegalArgumentException("Email or Mobile Number is required");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }

        log.info("Login attempt for loginId: {}", loginId);

        Optional<User> user = userRepository.findByEmail(loginId.trim());

        if (user.isEmpty()) {
            user = userRepository.findByMobileNumber(loginId.trim());
        }

        if (user.isEmpty() || !passwordEncoder.matches(password, user.get().getPassword())) {
            log.warn("Login failed for loginId: {}", loginId);
            throw new ResourceNotFoundException("Invalid Credentials");
        }

        log.info("Login successful for user ID: {}", user.get().getId());

        return user.get();
    }

    /**
     * Changes the password for a user identified by email.
     *
     * Note: This endpoint currently has no identity verification (no OTP or
     * current-password check). A future improvement should add OTP verification
     * before allowing password change.
     *
     * @param email       the user's registered email address
     * @param newPassword the new plain-text password to set
     * @throws IllegalArgumentException  if inputs are blank
     * @throws ResourceNotFoundException if email is not found
     */
    @Transactional
    public void changePassword(String email, String newPassword) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New Password is required");
        }

        log.info("Password change request for email: {}", email);

        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Email Not Found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        log.info("Password changed successfully for email: {}", email);
    }
}
