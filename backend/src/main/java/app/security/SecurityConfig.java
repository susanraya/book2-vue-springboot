package app.security;

import app.model.SessionRepository;
import app.model.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Requires a valid, unexpired session for every endpoint except sign-up, sign-in and the health
 * check. A signed-out visitor, or one whose session has expired or was ended by sign-out, is
 * refused with {@code NOT_AUTHENTICATED} rather than let through (AC-008, AC-009, NFR-003,
 * NFR-005).
 *
 * <p>{@link SessionAuthenticationFilter} authenticates the bearer token found in the {@code
 * Authorization} header against the {@code sessions} table; {@link ApiAuthenticationEntryPoint}
 * reports its absence, unknown value or expiry as the approved error body.
 */
@Configuration
public class SecurityConfig {

  @Bean
  SecurityFilterChain securityFilterChain(
      HttpSecurity http, SessionRepository sessionRepository, UserRepository userRepository)
      throws Exception {
    return http.csrf(csrf -> csrf.disable())
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .exceptionHandling(
            exceptions -> exceptions.authenticationEntryPoint(new ApiAuthenticationEntryPoint()))
        .authorizeHttpRequests(requests ->
            requests
                .requestMatchers(
                    "/api/auth/signup",
                    "/api/auth/login",
                    "/health",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html")
                .permitAll()
                .anyRequest()
                .authenticated())
        .addFilterBefore(
            new SessionAuthenticationFilter(sessionRepository, userRepository),
            UsernamePasswordAuthenticationFilter.class)
        .build();
  }
}
