package app.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * US-004: Signed-out visitors see only the sign-in page.
 *
 * <p>Covers AC-008 (a signed-out visitor's request for any other page is refused with no shelf or
 * book data) and AC-009 (an expired session's attempted action is refused and no data is exposed or
 * changed).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us004SessionAccessIT {

  @Autowired private MockMvc mockMvc;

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

  private String createShelf(String tok, String name) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/shelves")
                    .header("Authorization", "Bearer " + tok)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson(name)))
            .andExpect(status().isOk())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.shelfId");
  }

  private String addBook(String tok, String shelfId, String title, String author) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/shelves/" + shelfId + "/books")
                    .header("Authorization", "Bearer " + tok)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookJson(title, author)))
            .andExpect(status().isOk())
            .andReturn();

    return JsonPath.read(result.getResponse().getContentAsString(), "$.bookId");
  }

  private void logout(String tok) throws Exception {
    mockMvc
        .perform(post("/api/auth/logout").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk());
  }

  @Test
  void testTc022UnauthenticatedShelfListRequestIsBlocked() throws Exception {
    String email = "maria1@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);
    createShelf(tok, "Fantasy Favorites");

    mockMvc
        .perform(get("/api/shelves"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.shelves").doesNotExist());
  }

  @Test
  void testTc023UnauthenticatedBookListRequestIsBlocked() throws Exception {
    String email = "maria2@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);
    String shelfId = createShelf(tok, "Fantasy Favorites");
    addBook(tok, shelfId, "Dune", "Frank Herbert");

    mockMvc
        .perform(get("/api/shelves/" + shelfId + "/books"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.books").doesNotExist());
  }

  @Test
  void testTc026ExpiredSessionBlocksShelfRename() throws Exception {
    String email = "maria3@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);
    String shelfId = createShelf(tok, "Fantasy Favorites");

    logout(tok);

    mockMvc
        .perform(
            patch("/api/shelves/" + shelfId)
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Favorites 2026")))
        .andExpect(status().isUnauthorized());

    // re-sign in as Maria to confirm the shelf name is unchanged
    MvcResult reLoginResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andReturn();
    String reTok =
        JsonPath.read(reLoginResult.getResponse().getContentAsString(), "$.sessionToken");

    mockMvc
        .perform(get("/api/shelves").header("Authorization", "Bearer " + reTok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", org.hamcrest.Matchers.hasItem("Fantasy Favorites")))
        .andExpect(
            jsonPath(
                "$.*", org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("Favorites 2026"))));
  }

  @Test
  void testTc027ExpiredSessionBlocksAddingABook() throws Exception {
    String email = "maria4@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);
    String shelfId = createShelf(tok, "Fantasy Favorites");
    addBook(tok, shelfId, "Dune", "Frank Herbert");

    logout(tok);

    mockMvc
        .perform(
            post("/api/shelves/" + shelfId + "/books")
                .header("Authorization", "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson("Children of Dune", "Frank Herbert")))
        .andExpect(status().isUnauthorized());

    MvcResult reLoginResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andReturn();
    String reTok =
        JsonPath.read(reLoginResult.getResponse().getContentAsString(), "$.sessionToken");

    mockMvc
        .perform(
            get("/api/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + reTok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", org.hamcrest.Matchers.hasItem("Dune")))
        .andExpect(
            jsonPath(
                "$.*",
                org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("Children of Dune"))));
  }

  @Test
  void testTc028ExpiredSessionBlocksBookDeletion() throws Exception {
    String email = "maria5@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);
    String shelfId = createShelf(tok, "Fantasy Favorites");
    String bookId = addBook(tok, shelfId, "Dune", "Frank Herbert");

    logout(tok);

    mockMvc
        .perform(delete("/api/books/" + bookId).header("Authorization", "Bearer " + tok))
        .andExpect(status().isUnauthorized());

    MvcResult reLoginResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andReturn();
    String reTok =
        JsonPath.read(reLoginResult.getResponse().getContentAsString(), "$.sessionToken");

    mockMvc
        .perform(
            get("/api/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + reTok))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.*", org.hamcrest.Matchers.hasItem("Dune")));
  }

  @Test
  void testTc031ExpiredSessionBlocksViewingAShelfsBookList() throws Exception {
    String email = "maria6@example.com";
    String pw = UUID.randomUUID().toString();
    String tok = signUpAndSignIn(email, pw);
    String shelfId = createShelf(tok, "Fantasy Favorites");
    addBook(tok, shelfId, "Dune", "Frank Herbert");

    logout(tok);

    mockMvc
        .perform(get("/api/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + tok))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.books").doesNotExist());
  }
}
