package app.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
 * US-009: Rename a shelf.
 *
 * <p>Covers AC-018 (a shelf is renamed to a valid, unused name), AC-019 (renaming to a name already
 * used by another of the owner's shelves is rejected as taken) and AC-020 (renaming to an empty
 * name or a name longer than 100 characters is rejected with a reason).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us009RenameShelfIT {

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

    return login(email, pw);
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

  private String createShelf(String tok, String name) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/shelves")
                    .header("Authorization", "Bearer " + tok)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson(name)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value(name))
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.shelfId");
  }

  @Test
  void testTc055RenameAShelfToAValidUnusedName() throws Exception {
    String email = "maria@example.com";
    String pw = "Passw0rd1";
    String tok = signUpAndSignIn(email, pw);

    String sciFiId = createShelf(tok, "Sci-Fi");
    createShelf(tok, "Fantasy");

    mockMvc
        .perform(
            patch("/api/shelves/" + sciFiId)
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Science Fiction")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Science Fiction"));

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Science Fiction")))
        .andExpect(jsonPath("$.*", Matchers.hasItem("Fantasy")))
        .andExpect(jsonPath("$.*", Matchers.not(Matchers.hasItem("Sci-Fi"))));
  }

  @Test
  void testTc057RenameAShelfOwnedByAnotherUserIsRejected() throws Exception {
    String mariaEmail = "maria2@example.com";
    String mariaPw = "Passw0rd1";
    String mariaTok = signUpAndSignIn(mariaEmail, mariaPw);
    String sciFiId = createShelf(mariaTok, "Sci-Fi");

    String diegoEmail = "diego@example.com";
    String diegoPw = "Passw0rd2";
    String diegoTok = signUpAndSignIn(diegoEmail, diegoPw);

    mockMvc
        .perform(
            patch("/api/shelves/" + sciFiId)
                .header("Authorization", "Bearer " + diegoTok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Diego's Shelf")))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message").exists());

    String mariaTok2 = login(mariaEmail, mariaPw);

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + mariaTok2))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Sci-Fi")))
        .andExpect(jsonPath("$.*", Matchers.not(Matchers.hasItem("Diego's Shelf"))));
  }

  @Test
  void testTc058RenameAShelfToANameAlreadyUsedByAnotherOfTheOwnersShelves() throws Exception {
    String email = "maria3@example.com";
    String pw = "Passw0rd1";
    String tok = signUpAndSignIn(email, pw);

    String sciFiId = createShelf(tok, "Sci-Fi");
    createShelf(tok, "Fantasy");

    mockMvc
        .perform(
            patch("/api/shelves/" + sciFiId)
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Fantasy")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message", Matchers.containsStringIgnoringCase("taken")));

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Sci-Fi")));
  }

  @Test
  void testTc060RenameAShelfToAnEmptyNameIsRejected() throws Exception {
    String email = "maria4@example.com";
    String pw = "Passw0rd1";
    String tok = signUpAndSignIn(email, pw);

    String sciFiId = createShelf(tok, "Sci-Fi");

    mockMvc
        .perform(
            patch("/api/shelves/" + sciFiId)
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", Matchers.containsStringIgnoringCase("required")));

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Sci-Fi")));
  }

  @Test
  void testTc061RenameAShelfToANameLongerThan100CharactersIsRejected() throws Exception {
    String email = "maria5@example.com";
    String pw = "Passw0rd1";
    String tok = signUpAndSignIn(email, pw);

    String sciFiId = createShelf(tok, "Sci-Fi");

    String tooLongName = "a".repeat(101);

    mockMvc
        .perform(
            patch("/api/shelves/" + sciFiId)
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson(tooLongName)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", Matchers.containsStringIgnoringCase("long")));

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Sci-Fi")));
  }
}
