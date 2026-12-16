package app.shelf;

/** Body of PATCH /api/books/{bookId}: the new read state. */
public record BookPatchRequest(Boolean isRead) {}
