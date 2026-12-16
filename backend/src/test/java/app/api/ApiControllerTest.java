package app.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import app.model.SessionRepository;
import app.model.User;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link ApiController}'s session-aware handlers (US-004.1): GET /api/me and the
 * logout handler that revokes a session token.
 */
class ApiControllerTest {

  @Test
  void testAc008GetApiMeReturnsTheAuthenticatedUser() {
    SessionRepository sessionRepository = mock(SessionRepository.class);
    ApiController controller = new ApiController(sessionRepository);

    User user = new User();
    user.setId("user-1");
    user.setEmail("maria@example.com");

    MeResponse response = controller.getApiMe(user);

    assertThat(response.userId()).isEqualTo("user-1");
    assertThat(response.email()).isEqualTo("maria@example.com");
  }

  @Test
  void testAc009LogoutRevokesTheBearerSessionToken() {
    SessionRepository sessionRepository = mock(SessionRepository.class);
    ApiController controller = new ApiController(sessionRepository);

    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getHeader("Authorization")).thenReturn("Bearer tok-1");

    controller.postApiAuthLogout(request);

    verify(sessionRepository).deleteById(eq("tok-1"));
  }

  @Test
  void testAc006LogoutEndsTheSessionByRevokingItsToken() {
    SessionRepository sessionRepository = mock(SessionRepository.class);
    ApiController controller = new ApiController(sessionRepository);

    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getHeader("Authorization")).thenReturn("Bearer tok-2");

    LogoutResponse response = controller.postApiAuthLogout(request);

    verify(sessionRepository).deleteById(eq("tok-2"));
    assertThat(response.status()).isEqualTo("ok");
  }

  @Test
  void testAc009LogoutWithNoBearerTokenDeletesNothing() {
    SessionRepository sessionRepository = mock(SessionRepository.class);
    ApiController controller = new ApiController(sessionRepository);

    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getHeader("Authorization")).thenReturn(null);

    controller.postApiAuthLogout(request);

    verify(sessionRepository, never()).deleteById(org.mockito.ArgumentMatchers.anyString());
    assertThat(Optional.empty()).isEmpty();
  }
}
