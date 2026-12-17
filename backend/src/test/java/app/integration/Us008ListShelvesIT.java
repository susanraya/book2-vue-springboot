package app.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
 * US-008: View my list of shelves.
 *
 * <p>Covers AC-016 (a user sees all of their own shelves and none belonging to another user) and
 * AC-017 (a user who owns no shelves sees an empty list).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us008ListShelvesIT {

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

  private String login(String email, String pw) throws Exception {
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

  private void createShelf(String tok, String name) throws Exception {
    mockMvc
        .perform(
            post("/api/shelves")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson(name)))
        .andExpect(status().isCreated());
  }

  @Test
  void testTc033ShelfListReturnsOnlyTheSignedInUsersOwnShelves() throws Exception {
    String aliceEmail = "alice@example.com";
    String alicePw = "Str0ngP@ss1";
    String bobEmail = "bob@example.com";
    String bobPw = "Str0ngP@ss2";

    String aliceSignupTok = signUp(aliceEmail, alicePw);
    createShelf(aliceSignupTok, "Fiction");
    createShelf(aliceSignupTok, "Sci-Fi");

    String bobSignupTok = signUp(bobEmail, bobPw);
    createShelf(bobSignupTok, "Cookbooks");

    String aliceTok = login(aliceEmail, alicePw);

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + aliceTok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Fiction")))
        .andExpect(jsonPath("$.*", Matchers.hasItem("Sci-Fi")))
        .andExpect(jsonPath("$.*", Matchers.not(Matchers.hasItem("Cookbooks"))));
  }

  @Test
  void testTc035ShelfListIsEmptyForAUserWhoOwnsNoShelves() throws Exception {
    String carolEmail = "carol@example.com";
    String carolPw = "Str0ngP@ss3";

    signUp(carolEmail, carolPw);
    String carolTok = login(carolEmail, carolPw);

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + carolTok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasSize(0)));
  }
}
