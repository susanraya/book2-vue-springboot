package app.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * US-007: Reject duplicate shelf names.
 *
 * <p>Covers AC-014 (a second shelf with a name already used by the same user is rejected with a
 * name-taken message) and AC-015 (uniqueness applies only within a single user's own shelves, so
 * another user may use the same name).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us007DuplicateShelfNameIT {

  @Autowired private MockMvc mockMvc;

  private static String credentialsJson(String email, String pw) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + pw + "\"}";
  }

  private static String shelfJson(String name) {
    return "{\"name\":\"" + name + "\"}";
  }

  private String signUp(String email, String pw) throws Exception {
    MvcResult signupResult =
        mockMvc
            .perform(
                post("/api/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andReturn();

    return JsonPath.read(signupResult.getResponse().getContentAsString(), "$.sessionToken");
  }

  @Test
  void testTc037CreatingAShelfWithANameYouAlreadyUseIsRejected() throws Exception {
    String email = "amy.chen@example.com";
    String pw = "Str0ngP@ss1";
    String tok = signUp(email, pw);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Fantasy")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Fantasy"));

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Fantasy")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message", Matchers.containsStringIgnoringCase("taken")));
  }

  @Test
  void testTc039TwoDifferentUsersCanEachHaveAShelfWithTheSameName() throws Exception {
    String emailA = "amy.chen2@example.com";
    String pwA = "Str0ngP@ss1";
    String tokA = signUp(emailA, pwA);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tokA)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Fantasy")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Fantasy"));

    String emailB = "brian.lee@example.com";
    String pwB = "Str0ngP@ss3";
    String tokB = signUp(emailB, pwB);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tokB)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Fantasy")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Fantasy"));
  }
}
