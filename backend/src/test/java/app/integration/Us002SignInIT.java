package app.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * US-002: Sign in to my account.
 *
 * <p>Covers AC-004 (correct credentials start a session and unlock shelves) and AC-005 (mismatched
 * credentials are refused with a single generic failure message that never reveals which field was
 * wrong).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us002SignInIT {

  @Autowired private MockMvc mockMvc;

  private static String credentialsJson(String email, String pw) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + pw + "\"}";
  }

  private void signUp(String email, String pw) throws Exception {
    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentialsJson(email, pw)))
        .andExpect(status().isOk());
  }

  @Test
  void testTc001CorrectEmailAndPasswordStartASessionAndUnlockShelves() throws Exception {
    String email = "alice@example.com";
    String pw = UUID.randomUUID().toString();

    signUp(email, pw);

    MvcResult loginResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionToken").exists())
            .andReturn();

    String tok = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.sessionToken");

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk());
  }

  @Test
  void testTc003WrongPasswordGivesAGenericSignInFailure() throws Exception {
    String email = "carol@example.com";
    String pw = UUID.randomUUID().toString();
    String wrongPw = UUID.randomUUID().toString();

    signUp(email, pw);

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentialsJson(email, wrongPw)))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message").exists())
        .andExpect(
            jsonPath("$.message", Matchers.not(Matchers.containsStringIgnoringCase("password"))))
        .andExpect(jsonPath("$.sessionToken").doesNotExist());
  }

  @Test
  void testTc004UnregisteredEmailGivesTheSameGenericSignInFailureAsAWrongPassword()
      throws Exception {
    String registeredEmail = "carol2@example.com";
    String pw = UUID.randomUUID().toString();
    String wrongPw = UUID.randomUUID().toString();
    String ghostEmail = "ghost@example.com";

    signUp(registeredEmail, pw);

    MvcResult wrongPasswordResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(registeredEmail, wrongPw)))
            .andExpect(status().isUnauthorized())
            .andReturn();

    String wrongPasswordMessage =
        JsonPath.read(wrongPasswordResult.getResponse().getContentAsString(), "$.message");

    MvcResult unregisteredEmailResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(ghostEmail, pw)))
            .andExpect(status().isUnauthorized())
            .andExpect(
                jsonPath("$.message", Matchers.not(Matchers.containsStringIgnoringCase("email"))))
            .andExpect(jsonPath("$.sessionToken").doesNotExist())
            .andReturn();

    String unregisteredEmailMessage =
        JsonPath.read(unregisteredEmailResult.getResponse().getContentAsString(), "$.message");

    org.junit.jupiter.api.Assertions.assertEquals(wrongPasswordMessage, unregisteredEmailMessage);
  }
}
