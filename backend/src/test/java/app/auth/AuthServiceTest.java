package app.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import app.api.ApiException;
import app.api.ErrorCode;
import app.model.Session;
import app.model.SessionRepository;
import app.model.User;
import app.model.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private SessionRepository sessionRepository;

  private AuthService authService;

  @BeforeEach
  void setUp() {
    authService = new AuthService(userRepository, sessionRepository);
  }

  @Test
  void testAc001CreatesAccountWithHashedPasswordAndStartsSession() {
    when(userRepository.findByEmailIgnoreCase("newuser1@example.com")).thenReturn(Optional.empty());
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    when(sessionRepository.save(any(Session.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    SignupResponse response = authService.signUp("newuser1@example.com", "Str0ngP@ss1");

    assertThat(response.email()).isEqualTo("newuser1@example.com");
    assertThat(response.userId()).isNotBlank();
    assertThat(response.sessionToken()).isNotBlank();

    ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(savedUser.capture());
    assertThat(savedUser.getValue().getPasswordHash()).isNotEqualTo("Str0ngP@ss1");
    assertThat(savedUser.getValue().getPasswordHash()).startsWith("$2");
  }

  @Test
  void testAc002RejectsSignupForAnEmailAlreadyInUse() {
    User existing = new User();
    existing.setId("existing-id");
    existing.setEmail("dup@example.com");
    when(userRepository.findByEmailIgnoreCase("dup@example.com")).thenReturn(Optional.of(existing));

    assertThatThrownBy(() -> authService.signUp("dup@example.com", "AnotherPass2"))
        .isInstanceOf(ApiException.class)
        .extracting(exception -> ((ApiException) exception).getErrorCode())
        .isEqualTo(ErrorCode.EMAIL_ALREADY_IN_USE);

    verify(userRepository, never()).save(any(User.class));
  }

  @Test
  void testAc004SignsInWithCorrectEmailAndPasswordAndStartsASession() {
    User existing = new User();
    existing.setId("existing-id");
    existing.setEmail("alice@example.com");
    existing.setPasswordHash(
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
            .encode("Str0ngPass1!"));
    when(userRepository.findByEmailIgnoreCase("alice@example.com"))
        .thenReturn(Optional.of(existing));
    when(sessionRepository.save(any(Session.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    LoginResponse response = authService.signIn("alice@example.com", "Str0ngPass1!");

    assertThat(response.sessionToken()).isNotBlank();
    ArgumentCaptor<Session> savedSession = ArgumentCaptor.forClass(Session.class);
    verify(sessionRepository).save(savedSession.capture());
    assertThat(savedSession.getValue().getUser()).isEqualTo(existing);
  }

  @Test
  void testAc005RejectsAWrongPasswordWithAGenericFailure() {
    User existing = new User();
    existing.setId("existing-id");
    existing.setEmail("carol@example.com");
    existing.setPasswordHash(
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
            .encode("Str0ngPass3!"));
    when(userRepository.findByEmailIgnoreCase("carol@example.com"))
        .thenReturn(Optional.of(existing));

    assertThatThrownBy(() -> authService.signIn("carol@example.com", "WrongPass9!"))
        .isInstanceOf(ApiException.class)
        .extracting(exception -> ((ApiException) exception).getErrorCode())
        .isEqualTo(ErrorCode.SIGN_IN_FAILED);

    verify(sessionRepository, never()).save(any(Session.class));
  }

  @Test
  void testAc005RejectsAnUnregisteredEmailWithTheSameGenericFailure() {
    when(userRepository.findByEmailIgnoreCase("ghost@example.com")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> authService.signIn("ghost@example.com", "AnyPass1!"))
        .isInstanceOf(ApiException.class)
        .extracting(exception -> ((ApiException) exception).getErrorCode())
        .isEqualTo(ErrorCode.SIGN_IN_FAILED);

    verify(sessionRepository, never()).save(any(Session.class));
  }
}
