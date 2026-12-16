package app.api;

import org.springframework.http.HttpStatus;

/** One constant per error an endpoint in the approved API spec returns. */
public enum ErrorCode {
  EMAIL_ALREADY_IN_USE(HttpStatus.CONFLICT, "An account already exists for this email address."),
  VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "One or more fields are invalid.");

  private final HttpStatus status;
  private final String message;

  ErrorCode(HttpStatus status, String message) {
    this.status = status;
    this.message = message;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public String getMessage() {
    return message;
  }
}
