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
 * US-001: Sign up with email and password.
 *
 * <p>Covers AC-001 (account created, password hashed, session started), AC-002 (duplicate email
 * rejected) and AC-003 (missing email or password rejected).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us001SignupIT {

  @Autowired private MockMvc mockMvc;

  private static String signupJson(String email, String pw) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + pw + "\"}";
  }

  @Test
  void testTc014SignUpWithValidEmailAndPasswordCreatesAccountAndSignsUserIn() throws Exception {
    String email = "newuser1@example.com";
    String pw = UUID.randomUUID().toString();

    MvcResult signupResult =
        mockMvc
            .perform(
                post("/api/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(signupJson(email, pw)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionToken").exists())
            .andReturn();

    String tok = JsonPath.read(signupResult.getResponse().getContentAsString(), "$.sessionToken");

    mockMvc
        .perform(get("/api/me").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(email));
  }

  @Test
  void testTc016SignUpRejectedForAnEmailAlreadyInUse() throws Exception {
    String email = "dup@example.com";
    String firstPw = UUID.randomUUID().toString();

    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupJson(email, firstPw)))
        .andExpect(status().isOk());

    String secondPw = UUID.randomUUID().toString();

    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupJson(email, secondPw)))
        .andExpect(status().isConflict());
  }

  @Test
  void testTc018SignUpRejectedWhenEmailIsMissing() throws Exception {
    String pw = UUID.randomUUID().toString();

    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupJson("", pw)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value(Matchers.containsStringIgnoringCase("email")));
  }

  @Test
  void testTc019SignUpRejectedWhenPasswordIsMissing() throws Exception {
    String email = "missingpass@example.com";

    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupJson(email, "")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value(Matchers.containsStringIgnoringCase("password")));
  }
}
