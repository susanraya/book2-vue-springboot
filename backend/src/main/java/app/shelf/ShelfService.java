package app.shelf;

import app.api.ApiException;
import app.api.ErrorCode;
import app.model.Book;
import app.model.BookRepository;
import app.model.Shelve;
import app.model.ShelveRepository;
import app.model.User;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Owns the shelf and book data behind the shelves endpoints: creation, rename, deletion, listing,
 * and the books nested under a shelf. Every operation is scoped to the signed-in user: a shelf or
 * book that belongs to someone else is treated the same as one that does not exist.
 */
@Service
public class ShelfService {

  private final ShelveRepository shelveRepository;
  private final BookRepository bookRepository;

  public ShelfService(ShelveRepository shelveRepository, BookRepository bookRepository) {
    this.shelveRepository = shelveRepository;
    this.bookRepository = bookRepository;
  }

  /** The signed-in user's own shelves, oldest first; an empty list when they own none. */
  public List<Shelve> listShelves(User user) {
    return shelveRepository.findByUserIdOrderByCreatedAtAsc(user.getId());
  }

  /** Creates a shelf owned by the given user; rejects a name already used by this user. */
  public Shelve createShelf(User user, String name) {
    if (!shelveRepository.findByUserIdAndNameIgnoreCase(user.getId(), name).isEmpty()) {
      throw new ApiException(ErrorCode.SHELF_NAME_ALREADY_USED);
    }
    Shelve shelf = new Shelve();
    shelf.setId(UUID.randomUUID().toString());
    shelf.setUser(user);
    shelf.setName(name);
    shelf.setCreatedAt(LocalDateTime.now());
    return shelveRepository.save(shelf);
  }

  /**
   * Renames a shelf the given user owns; rejects a name already used by another of the user's
   * shelves.
   */
  public Shelve renameShelf(User user, String shelfId, String name) {
    Shelve shelf = ownedShelf(user, shelfId);
    boolean takenByAnotherShelf =
        shelveRepository.findByUserIdAndNameIgnoreCase(user.getId(), name).stream()
            .anyMatch(other -> !other.getId().equals(shelf.getId()));
    if (takenByAnotherShelf) {
      throw new ApiException(ErrorCode.SHELF_NAME_ALREADY_USED);
    }
    shelf.setName(name);
    return shelveRepository.save(shelf);
  }

  /** Deletes a shelf the given user owns, and every book on it; other shelves are untouched. */
  public void deleteShelf(User user, String shelfId) {
    Shelve shelf =
        shelveRepository
            .findById(shelfId)
            .filter(found -> found.getUser().getId().equals(user.getId()))
            .orElseThrow(() -> new ApiException(ErrorCode.SHELF_NOT_FOUND));
    bookRepository.findAll().stream()
        .filter(book -> book.getShelf().getId().equals(shelf.getId()))
        .forEach(book -> bookRepository.deleteById(book.getId()));
    shelveRepository.deleteById(shelf.getId());
  }

  /** The books on a shelf the given user owns, as a map of book id to title. */
  public Map<String, String> listBooks(User user, String shelfId) {
    Shelve shelf = ownedShelf(user, shelfId);
    Map<String, String> result = new LinkedHashMap<>();
    for (Book book : bookRepository.findAll()) {
      if (book.getShelf().getId().equals(shelf.getId())) {
        result.put(book.getId(), book.getTitle());
      }
    }
    return result;
  }

  /** Adds a book, defaulting to unread, to a shelf the given user owns. */
  public Book addBook(User user, String shelfId, String title, String author) {
    Shelve shelf = ownedShelf(user, shelfId);
    Book book = new Book();
    book.setId(UUID.randomUUID().toString());
    book.setShelf(shelf);
    book.setTitle(title);
    book.setAuthor(author);
    book.setIsRead(false);
    book.setCreatedAt(LocalDateTime.now());
    return bookRepository.save(book);
  }

  /** Toggles the read state of a book the given user owns (via its shelf). */
  public Book setBookRead(User user, String bookId, boolean isRead) {
    Book book = ownedBook(user, bookId);
    book.setIsRead(isRead);
    return bookRepository.save(book);
  }

  /** Deletes a book the given user owns (via its shelf). */
  public void deleteBook(User user, String bookId) {
    Book book = ownedBook(user, bookId);
    bookRepository.deleteById(book.getId());
  }

  private Shelve ownedShelf(User user, String shelfId) {
    Shelve shelf =
        shelveRepository
            .findById(shelfId)
            .orElseThrow(() -> new ApiException(ErrorCode.NOT_AUTHENTICATED));
    if (!shelf.getUser().getId().equals(user.getId())) {
      throw new ApiException(ErrorCode.NOT_AUTHENTICATED);
    }
    return shelf;
  }

  private Book ownedBook(User user, String bookId) {
    Book book =
        bookRepository
            .findById(bookId)
            .orElseThrow(() -> new ApiException(ErrorCode.NOT_AUTHENTICATED));
    if (!book.getShelf().getUser().getId().equals(user.getId())) {
      throw new ApiException(ErrorCode.NOT_AUTHENTICATED);
    }
    return book;
  }
}
