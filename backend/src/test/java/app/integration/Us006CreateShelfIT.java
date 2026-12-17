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
 * US-006: Create a shelf.
 *
 * <p>Covers AC-011 (a shelf with a valid, unused name is created and listed), AC-012 (a name over
 * 100 characters is rejected) and AC-013 (an empty name is rejected).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us006CreateShelfIT {

  @Autowired private MockMvc mockMvc;

  private static String credentialsJson(String email, String pw) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + pw + "\"}";
  }

  private static String shelfJson(String name) {
    return "{\"name\":\"" + name + "\"}";
  }

  private String signUpAndSignIn(String email, String pw) throws Exception {
    mockMvc
        .perform(
            post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentialsJson(email, pw)))
        .andExpect(status().isOk());

    MvcResult loginResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andReturn();

    return JsonPath.read(loginResult.getResponse().getContentAsString(), "$.sessionToken");
  }

  @Test
  void testTc047CreateShelfWithValidUniqueName() throws Exception {
    String email = "alice@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Sci-Fi Favorites")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Sci-Fi Favorites"));

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Sci-Fi Favorites")));
  }

  @Test
  void testTc049CreateShelfWithANameAlreadyUsedByTheSameUserFails() throws Exception {
    String email = "alice2@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Sci-Fi Favorites")))
        .andExpect(status().isCreated());

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Sci-Fi Favorites")))
        .andExpect(status().isConflict());

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Sci-Fi Favorites")))
        .andExpect(jsonPath("$.*", Matchers.hasSize(1)));
  }

  @Test
  void testTc051CreateShelfWithNameLongerThan100CharactersFails() throws Exception {
    String email = "alice3@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);

    String tooLongName = "A".repeat(101);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson(tooLongName)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", Matchers.containsStringIgnoringCase("long")));

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.not(Matchers.hasItem(tooLongName))));
  }

  @Test
  void testTc053CreateShelfWithEmptyNameFails() throws Exception {
    String email = "alice4@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", Matchers.containsStringIgnoringCase("required")));

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasSize(0)));
  }
}
