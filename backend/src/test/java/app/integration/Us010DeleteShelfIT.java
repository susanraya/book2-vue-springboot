package app.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.test.web.servlet.ResultMatcher;

/**
 * US-010: Delete a shelf and its books.
 *
 * <p>Covers AC-021 (deleting a shelf cascades to its books and removes the shelf from the list) and
 * AC-022 (deleting a shelf leaves the owner's other shelves and their books unaffected).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us010DeleteShelfIT {

  @Autowired private MockMvc mockMvc;

  private static final ResultMatcher STATUS_OK_OR_NO_CONTENT =
      result -> {
        int status = result.getResponse().getStatus();
        assertTrue(status == 200 || status == 204, "expected 200 or 204 but was " + status);
      };

  private static final ResultMatcher STATUS_FORBIDDEN_OR_NOT_FOUND =
      result -> {
        int status = result.getResponse().getStatus();
        assertTrue(status == 403 || status == 404, "expected 403 or 404 but was " + status);
      };

  private static String credentialsJson(String email, String pw) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + pw + "\"}";
  }

  private static String shelfJson(String name) {
    return "{\"name\":\"" + name + "\"}";
  }

  private static String bookJson(String title, String author) {
    return "{\"title\":\"" + title + "\",\"author\":\"" + author + "\"}";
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

  private void addBook(String tok, String shelfId, String title, String author) throws Exception {
    mockMvc
        .perform(
            post("/api/shelves/" + shelfId + "/books")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson(title, author)))
        .andExpect(status().isCreated());
  }

  @Test
  void testTc041DeletingAShelfRemovesTheShelfAndAllItsBooks() throws Exception {
    String email = "alice1@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);

    String shelfId = createShelf(tok, "Mystery Novels");
    addBook(tok, shelfId, "Dune", "Frank Herbert");
    addBook(tok, shelfId, "Neuromancer", "William Gibson");

    mockMvc
        .perform(delete("/api/shelves/" + shelfId).header("Authorization", "Bearer " + tok))
        .andExpect(STATUS_OK_OR_NO_CONTENT);

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.not(Matchers.hasItem("Mystery Novels"))));

    mockMvc
        .perform(get("/api/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + tok))
        .andExpect(status().isNotFound());
  }

  @Test
  void testTc043UserCannotDeleteAShelfTheyDoNotOwn() throws Exception {
    String bobEmail = "bob1@example.com";
    String bobPw = UUID.randomUUID().toString();
    String bobTok = signUpAndSignIn(bobEmail, bobPw);

    String bobShelfId = createShelf(bobTok, "Bob's Shelf");
    addBook(bobTok, bobShelfId, "Foundation", "Isaac Asimov");

    String aliceEmail = "alice2@example.com";
    String alicePw = UUID.randomUUID().toString();
    String aliceTok = signUpAndSignIn(aliceEmail, alicePw);

    mockMvc
        .perform(delete("/api/shelves/" + bobShelfId).header("Authorization", "Bearer " + aliceTok))
        .andExpect(STATUS_FORBIDDEN_OR_NOT_FOUND);

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + bobTok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Bob's Shelf")));

    mockMvc
        .perform(
            get("/api/shelves/" + bobShelfId + "/books")
                .header("Authorization", "Bearer " + bobTok))
        .andExpect(status().isOk())
        .andExpect(contentContains("Foundation"))
        .andExpect(contentContains("Isaac Asimov"));
  }

  @Test
  void testTc044DeletingAShelfThatNoLongerExistsFailsCleanly() throws Exception {
    String email = "alice3@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);

    createShelf(tok, "Keepers");

    mockMvc
        .perform(delete("/api/shelves/S-9999").header("Authorization", "Bearer " + tok))
        .andExpect(status().isNotFound());

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Keepers")));
  }

  @Test
  void testTc045DeletingOneShelfLeavesOtherShelvesAndTheirBooksUntouched() throws Exception {
    String email = "alice4@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);

    String mysteryShelfId = createShelf(tok, "Mystery Novels");
    addBook(tok, mysteryShelfId, "Dune", "Frank Herbert");

    String sciFiShelfId = createShelf(tok, "Sci-Fi Favorites");
    addBook(tok, sciFiShelfId, "Neuromancer", "William Gibson");

    mockMvc
        .perform(delete("/api/shelves/" + mysteryShelfId).header("Authorization", "Bearer " + tok))
        .andExpect(STATUS_OK_OR_NO_CONTENT);

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", Matchers.hasItem("Sci-Fi Favorites")))
        .andExpect(jsonPath("$.*", Matchers.not(Matchers.hasItem("Mystery Novels"))));

    mockMvc
        .perform(
            get("/api/shelves/" + sciFiShelfId + "/books").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk())
        .andExpect(contentContains("Neuromancer"))
        .andExpect(contentContains("William Gibson"));
  }

  private static ResultMatcher contentContains(String expected) {
    return result ->
        assertTrue(
            result.getResponse().getContentAsString().contains(expected),
            "expected response body to contain '" + expected + "'");
  }
}
