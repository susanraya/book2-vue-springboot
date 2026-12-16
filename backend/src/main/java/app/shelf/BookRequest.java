package app.shelf;

import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/shelves/{shelfId}/books: the book's title and author. */
public record BookRequest(
    @NotBlank(message = "title is required") String title,
    @NotBlank(message = "author is required") String author) {}
