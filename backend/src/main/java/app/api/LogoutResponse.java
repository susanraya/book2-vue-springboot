package app.api;

/** Body returned by POST /api/auth/logout: confirms the session was ended. */
public record LogoutResponse(String status) {}
