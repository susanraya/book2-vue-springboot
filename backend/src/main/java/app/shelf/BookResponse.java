package app.shelf;

import app.model.Book;

/** Body returned for a single book: its id, title, author and read state. */
public record BookResponse(String bookId, String title, String author, boolean isRead) {

  public static BookResponse from(Book book) {
    return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsRead());
  }
}
