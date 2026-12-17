package app.api;

import org.springframework.http.HttpStatus;

/** One constant per error an endpoint in the approved API spec returns. */
public enum ErrorCode {
  EMAIL_ALREADY_IN_USE(HttpStatus.CONFLICT, "An account already exists for this email address."),
  SIGN_IN_FAILED(HttpStatus.UNAUTHORIZED, "The email or password is incorrect."),
  VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "One or more fields are invalid."),
  NOT_AUTHENTICATED(
      HttpStatus.UNAUTHORIZED, "No valid session was presented; sign in and try again."),
  SHELF_NAME_ALREADY_USED(HttpStatus.CONFLICT, "A shelf with this name already exists."),
  SHELF_NOT_FOUND(HttpStatus.NOT_FOUND, "No shelf with this id exists for the signed-in user.");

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
