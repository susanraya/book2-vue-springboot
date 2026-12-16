package app.auth;

import app.api.ApiException;
import app.api.ErrorCode;
import app.model.Session;
import app.model.SessionRepository;
import app.model.User;
import app.model.UserRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/** Creates accounts and starts sessions for them. */
@Service
public class AuthService {

  private static final Duration SESSION_DURATION = Duration.ofDays(30);

  private final UserRepository userRepository;
  private final SessionRepository sessionRepository;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public AuthService(UserRepository userRepository, SessionRepository sessionRepository) {
    this.userRepository = userRepository;
    this.sessionRepository = sessionRepository;
  }

  /**
   * Creates an account for the given email and password, hashing the password with bcrypt, and
   * starts a session for it.
   *
   * @throws ApiException with {@link ErrorCode#EMAIL_ALREADY_IN_USE} when an account already exists
   *     for that email
   */
  public SignupResponse signUp(String email, String password) {
    if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
      throw new ApiException(ErrorCode.EMAIL_ALREADY_IN_USE);
    }

    User user = new User();
    user.setId(UUID.randomUUID().toString());
    user.setEmail(email);
    user.setPasswordHash(passwordEncoder.encode(password));
    user.setCreatedAt(LocalDateTime.now());
    userRepository.save(user);

    Session session = startSession(user);

    return new SignupResponse(user.getId(), user.getEmail(), session.getToken());
  }

  /**
   * Signs in with the given email and password and starts a session for the matching account.
   *
   * @throws ApiException with {@link ErrorCode#SIGN_IN_FAILED} when the email is not registered or
   *     the password does not match, without revealing which
   */
  public LoginResponse signIn(String email, String password) {
    User user =
        userRepository
            .findByEmailIgnoreCase(email)
            .filter(candidate -> passwordEncoder.matches(password, candidate.getPasswordHash()))
            .orElseThrow(() ->
                new ApiException(
                    ErrorCode.SIGN_IN_FAILED, "Those sign-in details could not be verified."));

    Session session = startSession(user);

    return new LoginResponse(session.getToken());
  }

  private Session startSession(User user) {
    Session session = new Session();
    session.setToken(UUID.randomUUID().toString());
    session.setUser(user);
    LocalDateTime now = LocalDateTime.now();
    session.setCreatedAt(now);
    session.setExpiresAt(now.plus(SESSION_DURATION));
    return sessionRepository.save(session);
  }
}
