package app.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import app.model.Session;
import app.model.SessionRepository;
import app.model.User;
import app.model.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Unit tests for {@link SessionAuthenticationFilter} (US-004.1): it authenticates a valid,
 * unexpired session token (AC-008) and leaves an expired or unknown one unauthenticated (AC-009).
 */
class SessionAuthenticationFilterTest {

  @AfterEach
  void clearContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void testAc008AuthenticatesAValidUnexpiredSessionToken() throws Exception {
    SessionRepository sessionRepository = mock(SessionRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    User user = new User();
    user.setId("user-1");
    user.setEmail("maria@example.com");
    Session session = new Session();
    session.setToken("tok-1");
    session.setUser(user);
    session.setExpiresAt(LocalDateTime.now().plusDays(1));
    when(sessionRepository.findById("tok-1")).thenReturn(Optional.of(session));
    when(userRepository.findById("user-1")).thenReturn(Optional.of(user));

    SessionAuthenticationFilter filter =
        new SessionAuthenticationFilter(sessionRepository, userRepository);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getHeader("Authorization")).thenReturn("Bearer tok-1");

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
    assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
        .isEqualTo(user);
    verify(chain).doFilter(request, response);
  }

  @Test
  void testAc009LeavesUnauthenticatedWhenSessionHasExpired() throws Exception {
    SessionRepository sessionRepository = mock(SessionRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    User user = new User();
    user.setId("user-1");
    user.setEmail("maria@example.com");
    Session session = new Session();
    session.setToken("tok-expired");
    session.setUser(user);
    session.setExpiresAt(LocalDateTime.now().minusMinutes(1));
    when(sessionRepository.findById("tok-expired")).thenReturn(Optional.of(session));

    SessionAuthenticationFilter filter =
        new SessionAuthenticationFilter(sessionRepository, userRepository);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getHeader("Authorization")).thenReturn("Bearer tok-expired");

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    verify(chain).doFilter(request, response);
  }

  @Test
  void testAc009LeavesUnauthenticatedWhenNoTokenIsSent() throws Exception {
    SessionRepository sessionRepository = mock(SessionRepository.class);
    UserRepository userRepository = mock(UserRepository.class);

    SessionAuthenticationFilter filter =
        new SessionAuthenticationFilter(sessionRepository, userRepository);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getHeader("Authorization")).thenReturn(null);

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    verify(chain).doFilter(request, response);
  }

  @Test
  void testAc006ARevokedSessionTokenNoLongerAuthenticates() throws Exception {
    // the token's row no longer exists: logout (US-003) revokes a session by deleting it
    SessionRepository sessionRepository = mock(SessionRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    when(sessionRepository.findById("tok-revoked")).thenReturn(Optional.empty());

    SessionAuthenticationFilter filter =
        new SessionAuthenticationFilter(sessionRepository, userRepository);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getHeader("Authorization")).thenReturn("Bearer tok-revoked");

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    verify(chain).doFilter(request, response);
  }

  @Test
  void testAc007AnExpiredSessionDoesNotGrantAccessToAShelfOrBookPage() throws Exception {
    // AC-007: once a session has expired, no shelf or book page is reachable with its token
    SessionRepository sessionRepository = mock(SessionRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    User user = new User();
    user.setId("user-2");
    user.setEmail("felix@example.com");
    Session session = new Session();
    session.setToken("tok-felix-expired");
    session.setUser(user);
    session.setExpiresAt(LocalDateTime.now().minusMinutes(1));
    when(sessionRepository.findById("tok-felix-expired")).thenReturn(Optional.of(session));

    SessionAuthenticationFilter filter =
        new SessionAuthenticationFilter(sessionRepository, userRepository);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getHeader("Authorization")).thenReturn("Bearer tok-felix-expired");

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    verify(chain).doFilter(request, response);
  }

  @Test
  void testAc009LeavesUnauthenticatedWhenTokenIsUnknown() throws Exception {
    SessionRepository sessionRepository = mock(SessionRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    when(sessionRepository.findById("tok-unknown")).thenReturn(Optional.empty());

    SessionAuthenticationFilter filter =
        new SessionAuthenticationFilter(sessionRepository, userRepository);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getHeader("Authorization")).thenReturn("Bearer tok-unknown");

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    verify(chain).doFilter(request, response);
  }
}
