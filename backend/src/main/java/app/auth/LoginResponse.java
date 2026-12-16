package app.auth;

/** Body returned by POST /api/auth/login: the opaque token for the new session. */
public record LoginResponse(String sessionToken) {}
