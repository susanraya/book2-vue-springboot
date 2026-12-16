package app.api;

import app.Stubs;
import io.swagger.v3.oas.annotations.Operation;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handlers for API.
 *
 * <p>Endpoints the approved API spec declares without naming a component that owns them.
 *
 * <p>Every handler is a stub returning a placeholder. The shape comes from the approved API spec;
 * the behaviour does not exist yet.
 */
@RestController
public class ApiController {

  /**
   * Create an account with email and password (both required, email unique) and start a session.
   */
  @Operation(
      operationId = "post_api_auth_signup",
      summary = "Create an account with email and password (both required, email unique) and start a session.")
  @PostMapping("/api/auth/signup")
  public Map<String, String> postApiAuthSignup() {
    return Stubs.notImplemented("POST /api/auth/signup");
  }

  /**
   * Sign in; returns an opaque session token in the body. Failure gives one generic message not
   * revealing which field was wrong.
   */
  @Operation(
      operationId = "post_api_auth_login",
      summary = "Sign in; returns an opaque session token in the body. Failure gives one generic message not revealing which field was wrong.")
  @PostMapping("/api/auth/login")
  public Map<String, String> postApiAuthLogin() {
    return Stubs.notImplemented("POST /api/auth/login");
  }

  /** End the current session by revoking the token server-side. */
  @Operation(
      operationId = "post_api_auth_logout",
      summary = "End the current session by revoking the token server-side.")
  @PostMapping("/api/auth/logout")
  public Map<String, String> postApiAuthLogout() {
    return Stubs.notImplemented("POST /api/auth/logout");
  }

  /** Return the signed-in user; used by the SPA route guard. */
  @Operation(
      operationId = "get_api_me",
      summary = "Return the signed-in user; used by the SPA route guard.")
  @GetMapping("/api/me")
  public Map<String, String> getApiMe() {
    return Stubs.notImplemented("GET /api/me");
  }

  /** List the signed-in user's shelves (own only). */
  @Operation(
      operationId = "get_api_shelves", summary = "List the signed-in user's shelves (own only).")
  @GetMapping("/api/shelves")
  public Map<String, String> getApiShelves() {
    return Stubs.notImplemented("GET /api/shelves");
  }

  /** Create a shelf; name 1-100 chars, unique per user. */
  @Operation(
      operationId = "post_api_shelves",
      summary = "Create a shelf; name 1-100 chars, unique per user.")
  @PostMapping("/api/shelves")
  public Map<String, String> postApiShelves() {
    return Stubs.notImplemented("POST /api/shelves");
  }

  /** Rename a shelf the user owns; same validation and uniqueness as create. */
  @Operation(
      operationId = "patch_api_shelves_by_shelfid",
      summary = "Rename a shelf the user owns; same validation and uniqueness as create.")
  @PatchMapping("/api/shelves/{shelfId}")
  public Map<String, String> patchApiShelvesByShelfid(@PathVariable("shelfId") String shelfId) {
    return Stubs.notImplemented("PATCH /api/shelves/{shelfId}");
  }

  /** Delete a shelf the user owns and all its books (cascade). */
  @Operation(
      operationId = "delete_api_shelves_by_shelfid",
      summary = "Delete a shelf the user owns and all its books (cascade).")
  @DeleteMapping("/api/shelves/{shelfId}")
  public Map<String, String> deleteApiShelvesByShelfid(@PathVariable("shelfId") String shelfId) {
    return Stubs.notImplemented("DELETE /api/shelves/{shelfId}");
  }

  /** List a shelf's books newest-first (no pagination); each shows title, author, read state. */
  @Operation(
      operationId = "get_api_shelves_by_shelfid_books",
      summary = "List a shelf's books newest-first (no pagination); each shows title, author, read state.")
  @GetMapping("/api/shelves/{shelfId}/books")
  public Map<String, String> getApiShelvesByShelfidBooks(@PathVariable("shelfId") String shelfId) {
    return Stubs.notImplemented("GET /api/shelves/{shelfId}/books");
  }

  /** Add a book (title and author required) to a shelf below capacity; defaults to unread. */
  @Operation(
      operationId = "post_api_shelves_by_shelfid_books",
      summary = "Add a book (title and author required) to a shelf below capacity; defaults to unread.")
  @PostMapping("/api/shelves/{shelfId}/books")
  public Map<String, String> postApiShelvesByShelfidBooks(@PathVariable("shelfId") String shelfId) {
    return Stubs.notImplemented("POST /api/shelves/{shelfId}/books");
  }

  /** Toggle a book's read state; title and author are not editable. */
  @Operation(
      operationId = "patch_api_books_by_bookid",
      summary = "Toggle a book's read state; title and author are not editable.")
  @PatchMapping("/api/books/{bookId}")
  public Map<String, String> patchApiBooksByBookid(@PathVariable("bookId") String bookId) {
    return Stubs.notImplemented("PATCH /api/books/{bookId}");
  }

  /** Delete a book the user owns. */
  @Operation(operationId = "delete_api_books_by_bookid", summary = "Delete a book the user owns.")
  @DeleteMapping("/api/books/{bookId}")
  public Map<String, String> deleteApiBooksByBookid(@PathVariable("bookId") String bookId) {
    return Stubs.notImplemented("DELETE /api/books/{bookId}");
  }
}
