package app.auth;

import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/auth/login: the email and password to sign in with. */
public record LoginRequest(
    @NotBlank(message = "email is required") String email,
    @NotBlank(message = "password is required") String password) {}
