package app.auth;

/** Body returned by POST /api/auth/signup: the created account and its new session. */
public record SignupResponse(String userId, String email, String sessionToken) {}
