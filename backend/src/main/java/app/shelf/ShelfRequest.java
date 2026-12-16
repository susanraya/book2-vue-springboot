package app.shelf;

import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/shelves and PATCH /api/shelves/{shelfId}: the shelf's name. */
public record ShelfRequest(@NotBlank(message = "name is required") String name) {}
