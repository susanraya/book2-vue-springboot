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
}
