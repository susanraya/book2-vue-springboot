package app.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * US-003: Sign out of my account.
 *
 * <p>Covers AC-006 (signing out ends the active session and returns the user to the sign-in page)
 * and AC-007 (after sign-out, any attempt to open a shelf or book page is refused and the sign-in
 * page is shown instead).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us003LogoutIT {

  @Autowired private MockMvc mockMvc;

  private static String credentialsJson(String email, String pw) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + pw + "\"}";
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
            .andExpect(jsonPath("$.sessionToken").exists())
            .andReturn();

    return JsonPath.read(loginResult.getResponse().getContentAsString(), "$.sessionToken");
  }

  @Test
  void testTc006SignOutEndsAnActiveSession() throws Exception {
    String email = "alice@example.com";
    String pw = UUID.randomUUID().toString();

    String tok = signUpAndSignIn(email, pw);

    mockMvc
        .perform(post("/api/auth/logout").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk());

    mockMvc
        .perform(get("/api/me").header("Authorization", "Bearer " + tok))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testTc008SigningOutTwiceWithTheSameTokenFailsTheSecondTime() throws Exception {
    String email = "bob@example.com";
    String pw = UUID.randomUUID().toString();

    String tok = signUpAndSignIn(email, pw);

    mockMvc
        .perform(post("/api/auth/logout").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk());

    mockMvc
        .perform(post("/api/auth/logout").header("Authorization", "Bearer " + tok))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testTc009ListingShelvesIsRefusedRightAfterSignOut() throws Exception {
    String email = "carol@example.com";
    String pw = UUID.randomUUID().toString();

    String tok = signUpAndSignIn(email, pw);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Fiction\"}"))
        .andExpect(status().isCreated());

    mockMvc
        .perform(post("/api/auth/logout").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk());

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.shelves").doesNotExist());
  }

  @Test
  void testTc010ListingAShelfsBooksIsRefusedRightAfterSignOut() throws Exception {
    String email = "dana@example.com";
    String pw = UUID.randomUUID().toString();

    String tok = signUpAndSignIn(email, pw);

    MvcResult shelfResult =
        mockMvc
            .perform(
                post("/api/shelves")
                    .header("Authorization", "Bearer " + tok)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\":\"Mystery\"}"))
            .andExpect(status().isOk())
            .andReturn();
    String shelfId = JsonPath.read(shelfResult.getResponse().getContentAsString(), "$.shelfId");

    mockMvc
        .perform(
            post("/api/shelves/" + shelfId + "/books")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Gone Girl\",\"author\":\"Gillian Flynn\"}"))
        .andExpect(status().isOk());

    mockMvc
        .perform(post("/api/auth/logout").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk());

    mockMvc
        .perform(get("/api/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + tok))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.books").doesNotExist());
  }

  @Test
  @Disabled("[KNOWN-LIMIT] needs a real wait past the configured session timeout")
  void testTc012ListingShelvesIsRefusedOnceTheSessionHasExpired() throws Exception {
    String email = "felix@example.com";
    String pw = UUID.randomUUID().toString();

    String tok = signUpAndSignIn(email, pw);

    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Biography\"}"))
        .andExpect(status().isOk());

    // The case asks to advance the simulated clock 1 minute beyond the configured session
    // timeout. No test hook exists to simulate or advance the server's clock, and the sandbox
    // forbids a real wait of minutes or hours, so this test is disabled rather than changed.

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.shelves").doesNotExist());
  }
}
