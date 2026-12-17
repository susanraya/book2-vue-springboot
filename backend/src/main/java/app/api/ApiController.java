package app.api;

import app.model.SessionRepository;
import app.model.User;
import app.security.SessionAuthenticationFilter;
import app.shelf.BookPatchRequest;
import app.shelf.BookRequest;
import app.shelf.BookResponse;
import app.shelf.ShelfRequest;
import app.shelf.ShelfResponse;
import app.shelf.ShelfService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handlers for API.
 *
 * <p>Endpoints the approved API spec declares without naming a component that owns them.
 *
 * <p>GET /api/me and POST /api/auth/logout back the session-aware route guard of US-004. The shelf
 * and book endpoints are backed by {@link ShelfService}, scoped to the signed-in user.
 */
@RestController
public class ApiController {

  private final SessionRepository sessionRepository;
  private final ShelfService shelfService;

  /**
   * Kept for unit tests that only exercise the session-aware handlers and construct this controller
   * directly, without a {@link ShelfService}.
   */
  public ApiController(SessionRepository sessionRepository) {
    this(sessionRepository, null);
  }

  @Autowired
  public ApiController(SessionRepository sessionRepository, ShelfService shelfService) {
    this.sessionRepository = sessionRepository;
    this.shelfService = shelfService;
  }

  /** End the current session by revoking the token server-side. */
  @Operation(
      operationId = "post_api_auth_logout",
      summary = "End the current session by revoking the token server-side.")
  @ApiResponse(responseCode = "200", description = "The session was ended")
  @ApiResponse(
      responseCode = "401",
      description = "No session, or the session has already expired or been revoked",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @PostMapping("/api/auth/logout")
  public LogoutResponse postApiAuthLogout(HttpServletRequest request) {
    SessionAuthenticationFilter.extractToken(request).ifPresent(sessionRepository::deleteById);
    return new LogoutResponse("ok");
  }

  /** Return the signed-in user; used by the SPA route guard. */
  @Operation(
      operationId = "get_api_me",
      summary = "Return the signed-in user; used by the SPA route guard.")
  @ApiResponse(responseCode = "200", description = "The signed-in user")
  @ApiResponse(
      responseCode = "401",
      description = "No session, or the session has expired",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @GetMapping("/api/me")
  public MeResponse getApiMe(@AuthenticationPrincipal User user) {
    return new MeResponse(user.getId(), user.getEmail());
  }

  /** Rename a shelf the user owns; same validation and uniqueness as create. */
  @Operation(
      operationId = "patch_api_shelves_by_shelfid",
      summary = "Rename a shelf the user owns; same validation and uniqueness as create.")
  @ApiResponse(responseCode = "200", description = "The shelf was renamed")
  @ApiResponse(
      responseCode = "400",
      description = "The name is missing or longer than 100 characters",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "401",
      description = "No shelf with this id is owned by the signed-in user",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "409",
      description = "The signed-in user already has another shelf with this name",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @PatchMapping("/api/shelves/{shelfId}")
  public ShelfResponse patchApiShelvesByShelfid(
      @AuthenticationPrincipal User user,
      @PathVariable("shelfId") String shelfId,
      @Valid @RequestBody ShelfRequest body) {
    return ShelfResponse.from(shelfService.renameShelf(user, shelfId, body.name()));
  }

  /** Delete a shelf the user owns and all its books (cascade). */
  @Operation(
      operationId = "delete_api_shelves_by_shelfid",
      summary = "Delete a shelf the user owns and all its books (cascade).")
  @ApiResponse(responseCode = "204", description = "The shelf and its books were deleted")
  @ApiResponse(
      responseCode = "404",
      description = "No shelf with this id is owned by the signed-in user",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @DeleteMapping("/api/shelves/{shelfId}")
  public void deleteApiShelvesByShelfid(
      @AuthenticationPrincipal User user, @PathVariable("shelfId") String shelfId) {
    shelfService.deleteShelf(user, shelfId);
  }

  /** List a shelf's books newest-first (no pagination); each shows title, author, read state. */
  @Operation(
      operationId = "get_api_shelves_by_shelfid_books",
      summary =
          "List a shelf's books newest-first (no pagination); each shows title, author, read state.")
  @GetMapping("/api/shelves/{shelfId}/books")
  public Map<String, String> getApiShelvesByShelfidBooks(
      @AuthenticationPrincipal User user, @PathVariable("shelfId") String shelfId) {
    return shelfService.listBooks(user, shelfId);
  }

  /** Add a book (title and author required) to a shelf below capacity; defaults to unread. */
  @Operation(
      operationId = "post_api_shelves_by_shelfid_books",
      summary =
          "Add a book (title and author required) to a shelf below capacity; defaults to unread.")
  @PostMapping("/api/shelves/{shelfId}/books")
  public BookResponse postApiShelvesByShelfidBooks(
      @AuthenticationPrincipal User user,
      @PathVariable("shelfId") String shelfId,
      @Valid @RequestBody BookRequest body) {
    return BookResponse.from(shelfService.addBook(user, shelfId, body.title(), body.author()));
  }

  /** Toggle a book's read state; title and author are not editable. */
  @Operation(
      operationId = "patch_api_books_by_bookid",
      summary = "Toggle a book's read state; title and author are not editable.")
  @PatchMapping("/api/books/{bookId}")
  public BookResponse patchApiBooksByBookid(
      @AuthenticationPrincipal User user,
      @PathVariable("bookId") String bookId,
      @RequestBody BookPatchRequest body) {
    boolean isRead = body.isRead() != null && body.isRead();
    return BookResponse.from(shelfService.setBookRead(user, bookId, isRead));
  }

  /** Delete a book the user owns. */
  @Operation(operationId = "delete_api_books_by_bookid", summary = "Delete a book the user owns.")
  @DeleteMapping("/api/books/{bookId}")
  public Map<String, String> deleteApiBooksByBookid(
      @AuthenticationPrincipal User user, @PathVariable("bookId") String bookId) {
    shelfService.deleteBook(user, bookId);
    return Map.of("status", "ok");
  }
}
