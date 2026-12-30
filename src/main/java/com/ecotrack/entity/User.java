package com.ecotrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JPA entity representing an EcoTrackAI user.
 *
 * Validation annotations are for API-level input validation via @Valid.
 * Note: password validation (min length) is checked here for registration
 * but the password is encoded before persisting — so the raw length check
 * only applies to the incoming request body, not the stored hash.
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Please enter your Full Name")
    @Size(
        min = 3,
        max = 50,
        message = "Full Name must contain 3 to 50 characters"
    )
    private String name;

    @NotBlank(message = "Please enter your Email Address")
    @Email(message = "Please enter a valid Email Address")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Please enter your Mobile Number")
    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "Mobile Number must be exactly 10 digits"
    )
    @Column(unique = true, nullable = false)
    private String mobileNumber;

    @NotBlank(message = "Please enter your Password")
    @Size(
        min = 8,
        message = "Password must be at least 8 characters long"
    )
    @Column(nullable = false)
    private String password;

    // Nullable — only set during password reset flow
    private String resetToken;

    private Long resetTokenExpiry;
}