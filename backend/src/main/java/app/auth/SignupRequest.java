package app.auth;

import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/auth/signup: the email and password to create an account with. */
public record SignupRequest(
    @NotBlank(message = "email is required") String email,
    @NotBlank(message = "password is required") String password) {}
