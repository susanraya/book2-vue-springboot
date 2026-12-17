package app.shelf;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/shelves and PATCH /api/shelves/{shelfId}: the shelf's name. */
public record ShelfRequest(
    @NotBlank(message = "name is required")
        @Size(max = 100, message = "name is too long: it must be 100 characters or fewer")
        String name) {}
