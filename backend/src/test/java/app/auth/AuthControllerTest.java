package app.auth;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.api.ApiException;
import app.api.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private AuthService authService;

  private static String signupJson(String email, String password) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
  }

  private static String loginJson(String email, String password) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
  }

  @Test
  void testAc001SignsUpAndReturnsSessionToken() throws Exception {
    when(authService.signUp("newuser1@example.com", "Str0ngP@ss1"))
        .thenReturn(new SignupResponse("user-1", "newuser1@example.com", "tok-1"));

    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupJson("newuser1@example.com", "Str0ngP@ss1")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("newuser1@example.com"))
        .andExpect(jsonPath("$.sessionToken").value("tok-1"));
  }

  @Test
  void testAc002ReturnsConflictWhenServiceRejectsDuplicateEmail() throws Exception {
    when(authService.signUp(eq("dup@example.com"), eq("AnotherPass2")))
        .thenThrow(new ApiException(ErrorCode.EMAIL_ALREADY_IN_USE));

    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupJson("dup@example.com", "AnotherPass2")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_IN_USE"));
  }

  @Test
  void testAc003RejectsMissingEmail() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupJson("", "Str0ngP@ss3")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("email is required"));

    verifyNoInteractions(authService);
  }

  @Test
  void testAc003RejectsMissingPassword() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupJson("missingpass@example.com", "")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("password is required"));

    verifyNoInteractions(authService);
  }

  @Test
  void testAc004SignsInAndReturnsSessionToken() throws Exception {
    when(authService.signIn("alice@example.com", "Str0ngPass1!"))
        .thenReturn(new LoginResponse("tok-2"));

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("alice@example.com", "Str0ngPass1!")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.sessionToken").value("tok-2"));
  }

  @Test
  void testAc005ReturnsGenericFailureWhenServiceRejectsCredentials() throws Exception {
    when(authService.signIn(eq("carol@example.com"), eq("WrongPass9!")))
        .thenThrow(new ApiException(ErrorCode.SIGN_IN_FAILED));

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("carol@example.com", "WrongPass9!")))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("SIGN_IN_FAILED"));
  }
}
