package app.shelf;

import app.api.ApiError;
import app.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Handlers for the shelf endpoints of US-006 and US-008. */
@RestController
public class ShelfController {

  private final ShelfService shelfService;

  public ShelfController(ShelfService shelfService) {
    this.shelfService = shelfService;
  }

  /** List the signed-in user's shelves (own only). */
  @Operation(
      operationId = "get_api_shelves",
      summary = "List the signed-in user's shelves (own only).")
  @ApiResponse(responseCode = "200", description = "The signed-in user's own shelves")
  @GetMapping("/api/shelves")
  public List<ShelfResponse> getApiShelves(@AuthenticationPrincipal User user) {
    return shelfService.listShelves(user).stream().map(ShelfResponse::from).toList();
  }

  /** Create a shelf; name 1-100 chars, unique per user. */
  @Operation(
      operationId = "post_api_shelves",
      summary = "Create a shelf; name 1-100 chars, unique per user.")
  @ApiResponse(responseCode = "201", description = "The shelf was created")
  @ApiResponse(
      responseCode = "400",
      description = "The name is missing or longer than 100 characters",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "409",
      description = "The signed-in user already has a shelf with this name",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping("/api/shelves")
  public ShelfResponse postApiShelves(
      @AuthenticationPrincipal User user, @Valid @RequestBody ShelfRequest body) {
    return ShelfResponse.from(shelfService.createShelf(user, body.name()));
  }
}
