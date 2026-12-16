package app.api;

/** The error body returned by every endpoint on failure, named by the error code it reports. */
public record ApiError(String code, String message) {}
