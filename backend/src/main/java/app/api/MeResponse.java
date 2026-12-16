package app.api;

/** Body returned by GET /api/me: the signed-in user, used by the SPA route guard. */
public record MeResponse(String userId, String email) {}
