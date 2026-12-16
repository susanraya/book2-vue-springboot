package app.shelf;

import app.model.Shelve;

/** Body returned for a single shelf: its id and name. */
public record ShelfResponse(String shelfId, String name) {

  public static ShelfResponse from(Shelve shelve) {
    return new ShelfResponse(shelve.getId(), shelve.getName());
  }
}
