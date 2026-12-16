package app.security;

import app.model.SessionRepository;
import app.model.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Reads the bearer session token from the {@code Authorization} header, and when it names a session
 * that exists and has not expired, authenticates the request as that session's user. An absent,
 * unknown or expired token simply leaves the request unauthenticated; {@link SecurityConfig} then
 * refuses it for any endpoint that requires a signed-in user (AC-008, AC-009).
 */
public class SessionAuthenticationFilter extends OncePerRequestFilter {

  private static final String BEARER_PREFIX = "Bearer ";

  private final SessionRepository sessionRepository;
  private final UserRepository userRepository;

  public SessionAuthenticationFilter(
      SessionRepository sessionRepository, UserRepository userRepository) {
    this.sessionRepository = sessionRepository;
    this.userRepository = userRepository;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    extractToken(request)
        .flatMap(sessionRepository::findById)
        .filter(session -> session.getExpiresAt().isAfter(LocalDateTime.now()))
        // Loaded fresh by id, not through the session's lazy association: open-in-view is off,
        // so a proxy fetched through the session would outlive its Hibernate session and fail
        // the moment a handler reads one of its fields.
        .flatMap(session -> userRepository.findById(session.getUser().getId()))
        .ifPresent(user -> {
          var authentication = new UsernamePasswordAuthenticationToken(user, null, List.of());
          SecurityContextHolder.getContext().setAuthentication(authentication);
        });
    filterChain.doFilter(request, response);
  }

  public static Optional<String> extractToken(HttpServletRequest request) {
    String header = request.getHeader("Authorization");
    if (header == null || !header.startsWith(BEARER_PREFIX)) {
      return Optional.empty();
    }
    String token = header.substring(BEARER_PREFIX.length()).strip();
    return token.isEmpty() ? Optional.empty() : Optional.of(token);
  }
}
