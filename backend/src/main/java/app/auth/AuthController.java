package app.auth;

import app.api.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Handlers for the auth signup endpoint. */
@RestController
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  /**
   * Create an account with email and password (both required, email unique) and start a session.
   */
  @Operation(
      operationId = "post_api_auth_signup",
      summary =
          "Create an account with email and password (both required, email unique) and start a"
              + " session.")
  @ApiResponse(responseCode = "200", description = "Account created and session started")
  @ApiResponse(
      responseCode = "400",
      description = "Email or password missing",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "409",
      description = "Email already in use",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @PostMapping("/api/auth/signup")
  public SignupResponse postApiAuthSignup(@Valid @RequestBody SignupRequest body) {
    return authService.signUp(body.email(), body.password());
  }
}
