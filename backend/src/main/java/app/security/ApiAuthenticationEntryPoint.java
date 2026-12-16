package app.security;

import app.api.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

/**
 * Writes the approved {@link app.api.ApiError} body, with {@link ErrorCode#NOT_AUTHENTICATED}, for
 * a request that reaches a protected endpoint with no valid session: no token, an unknown token, or
 * one whose session has expired (AC-008, AC-009).
 */
public class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {

  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException)
      throws IOException {
    ErrorCode errorCode = ErrorCode.NOT_AUTHENTICATED;
    response.setStatus(errorCode.getStatus().value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response
        .getWriter()
        .write(
            "{\"code\":\""
                + errorCode.name()
                + "\",\"message\":\""
                + errorCode.getMessage()
                + "\"}");
  }
}
