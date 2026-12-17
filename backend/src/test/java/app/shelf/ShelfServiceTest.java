package app.shelf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import app.api.ApiException;
import app.api.ErrorCode;
import app.model.BookRepository;
import app.model.Shelve;
import app.model.ShelveRepository;
import app.model.User;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShelfServiceTest {

  @Mock private ShelveRepository shelveRepository;
  @Mock private BookRepository bookRepository;

  private ShelfService shelfService;

  @BeforeEach
  void setUp() {
    shelfService = new ShelfService(shelveRepository, bookRepository);
  }

  @Test
  void testAc014RejectsATakenShelfNameForTheSameUser() {
    User user = new User();
    user.setId("user-1");
    Shelve existing = new Shelve();
    existing.setId("shelf-1");
    existing.setUser(user);
    existing.setName("Fantasy");
    when(shelveRepository.findByUserIdAndNameIgnoreCase("user-1", "Fantasy"))
        .thenReturn(List.of(existing));

    assertThatThrownBy(() -> shelfService.createShelf(user, "Fantasy"))
        .isInstanceOf(ApiException.class)
        .extracting(exception -> ((ApiException) exception).getErrorCode())
        .isEqualTo(ErrorCode.SHELF_NAME_ALREADY_USED);

    verify(shelveRepository, never()).save(any(Shelve.class));
  }

  @Test
  void testAc015AllowsTheSameShelfNameForADifferentUser() {
    User userA = new User();
    userA.setId("user-a");
    User userB = new User();
    userB.setId("user-b");
    when(shelveRepository.findByUserIdAndNameIgnoreCase(eq("user-b"), eq("Fantasy")))
        .thenReturn(Collections.emptyList());
    when(shelveRepository.save(any(Shelve.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Shelve created = shelfService.createShelf(userB, "Fantasy");

    assertThat(created.getName()).isEqualTo("Fantasy");
    assertThat(created.getUser()).isEqualTo(userB);
    verify(shelveRepository).save(any(Shelve.class));
  }

  @Test
  void testAc016ListsOnlyTheSignedInUsersOwnShelves() {
    User alice = new User();
    alice.setId("user-alice");
    Shelve fiction = new Shelve();
    fiction.setId("shelf-1");
    fiction.setUser(alice);
    fiction.setName("Fiction");
    Shelve sciFi = new Shelve();
    sciFi.setId("shelf-2");
    sciFi.setUser(alice);
    sciFi.setName("Sci-Fi");
    when(shelveRepository.findByUserIdOrderByCreatedAtAsc("user-alice"))
        .thenReturn(List.of(fiction, sciFi));

    List<Shelve> result = shelfService.listShelves(alice);

    assertThat(result).containsExactly(fiction, sciFi);
    assertThat(result).extracting(Shelve::getName).doesNotContain("Cookbooks");
  }

  @Test
  void testAc017ReturnsAnEmptyListForAUserWithNoShelves() {
    User carol = new User();
    carol.setId("user-carol");
    when(shelveRepository.findByUserIdOrderByCreatedAtAsc("user-carol"))
        .thenReturn(Collections.emptyList());

    List<Shelve> result = shelfService.listShelves(carol);

    assertThat(result).isEmpty();
  }

  @Test
  void testAc018RenamesAnOwnedShelfToAnUnusedName() {
    User maria = new User();
    maria.setId("user-maria");
    Shelve shelf = new Shelve();
    shelf.setId("shelf-100");
    shelf.setUser(maria);
    shelf.setName("Sci-Fi");
    when(shelveRepository.findById("shelf-100")).thenReturn(java.util.Optional.of(shelf));
    when(shelveRepository.findByUserIdAndNameIgnoreCase("user-maria", "Science Fiction"))
        .thenReturn(Collections.emptyList());
    when(shelveRepository.save(any(Shelve.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Shelve renamed = shelfService.renameShelf(maria, "shelf-100", "Science Fiction");

    assertThat(renamed.getName()).isEqualTo("Science Fiction");
    verify(shelveRepository).save(shelf);
  }

  @Test
  void testAc018AllowsRenamingAShelfToItsOwnCurrentName() {
    User maria = new User();
    maria.setId("user-maria");
    Shelve shelf = new Shelve();
    shelf.setId("shelf-100");
    shelf.setUser(maria);
    shelf.setName("Sci-Fi");
    when(shelveRepository.findById("shelf-100")).thenReturn(java.util.Optional.of(shelf));
    when(shelveRepository.findByUserIdAndNameIgnoreCase("user-maria", "Sci-Fi"))
        .thenReturn(List.of(shelf));
    when(shelveRepository.save(any(Shelve.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Shelve renamed = shelfService.renameShelf(maria, "shelf-100", "Sci-Fi");

    assertThat(renamed.getName()).isEqualTo("Sci-Fi");
  }

  @Test
  void testAc019RejectsRenamingToANameUsedByAnotherOfTheOwnersShelves() {
    User maria = new User();
    maria.setId("user-maria");
    Shelve sciFi = new Shelve();
    sciFi.setId("shelf-100");
    sciFi.setUser(maria);
    sciFi.setName("Sci-Fi");
    Shelve fantasy = new Shelve();
    fantasy.setId("shelf-101");
    fantasy.setUser(maria);
    fantasy.setName("Fantasy");
    when(shelveRepository.findById("shelf-100")).thenReturn(java.util.Optional.of(sciFi));
    when(shelveRepository.findByUserIdAndNameIgnoreCase("user-maria", "Fantasy"))
        .thenReturn(List.of(fantasy));

    assertThatThrownBy(() -> shelfService.renameShelf(maria, "shelf-100", "Fantasy"))
        .isInstanceOf(ApiException.class)
        .extracting(exception -> ((ApiException) exception).getErrorCode())
        .isEqualTo(ErrorCode.SHELF_NAME_ALREADY_USED);

    verify(shelveRepository, never()).save(any(Shelve.class));
  }

  @Test
  void testAc021DeletingAShelfDeletesItAndAllItsBooks() {
    User alice = new User();
    alice.setId("user-alice");
    Shelve shelf = new Shelve();
    shelf.setId("shelf-1");
    shelf.setUser(alice);
    shelf.setName("Mystery Novels");

    app.model.Book book1 = new app.model.Book();
    book1.setId("book-1");
    book1.setShelf(shelf);
    app.model.Book book2 = new app.model.Book();
    book2.setId("book-2");
    book2.setShelf(shelf);

    when(shelveRepository.findById("shelf-1")).thenReturn(java.util.Optional.of(shelf));
    when(bookRepository.findAll()).thenReturn(List.of(book1, book2));

    shelfService.deleteShelf(alice, "shelf-1");

    verify(bookRepository).deleteById("book-1");
    verify(bookRepository).deleteById("book-2");
    verify(shelveRepository).deleteById("shelf-1");
  }

  @Test
  void testAc022DeletingAShelfLeavesOtherShelvesAndTheirBooksUntouched() {
    User alice = new User();
    alice.setId("user-alice");
    Shelve toDelete = new Shelve();
    toDelete.setId("shelf-1");
    toDelete.setUser(alice);
    toDelete.setName("Mystery Novels");
    Shelve other = new Shelve();
    other.setId("shelf-2");
    other.setUser(alice);
    other.setName("Sci-Fi Favorites");

    app.model.Book ownBook = new app.model.Book();
    ownBook.setId("book-1");
    ownBook.setShelf(toDelete);
    app.model.Book otherBook = new app.model.Book();
    otherBook.setId("book-2");
    otherBook.setShelf(other);

    when(shelveRepository.findById("shelf-1")).thenReturn(java.util.Optional.of(toDelete));
    when(bookRepository.findAll()).thenReturn(List.of(ownBook, otherBook));

    shelfService.deleteShelf(alice, "shelf-1");

    verify(bookRepository).deleteById("book-1");
    verify(bookRepository, never()).deleteById("book-2");
    verify(shelveRepository).deleteById("shelf-1");
    verify(shelveRepository, never()).deleteById("shelf-2");
  }

  @Test
  void testAc021RejectsDeletingAShelfOwnedByAnotherUser() {
    User alice = new User();
    alice.setId("user-alice");
    User bob = new User();
    bob.setId("user-bob");
    Shelve bobsShelf = new Shelve();
    bobsShelf.setId("shelf-9");
    bobsShelf.setUser(bob);
    bobsShelf.setName("Bob's Shelf");
    when(shelveRepository.findById("shelf-9")).thenReturn(java.util.Optional.of(bobsShelf));

    assertThatThrownBy(() -> shelfService.deleteShelf(alice, "shelf-9"))
        .isInstanceOf(ApiException.class)
        .extracting(exception -> ((ApiException) exception).getErrorCode())
        .isEqualTo(ErrorCode.SHELF_NOT_FOUND);

    verify(shelveRepository, never()).deleteById(any(String.class));
    verify(bookRepository, never()).deleteById(any(String.class));
  }

  @Test
  void testAc021DeletingANonexistentShelfFailsCleanly() {
    User alice = new User();
    alice.setId("user-alice");
    when(shelveRepository.findById("shelf-missing")).thenReturn(java.util.Optional.empty());

    assertThatThrownBy(() -> shelfService.deleteShelf(alice, "shelf-missing"))
        .isInstanceOf(ApiException.class)
        .extracting(exception -> ((ApiException) exception).getErrorCode())
        .isEqualTo(ErrorCode.SHELF_NOT_FOUND);

    verify(shelveRepository, never()).deleteById(any(String.class));
  }

  @Test
  void testAc018RejectsRenamingAShelfOwnedByAnotherUser() {
    User maria = new User();
    maria.setId("user-maria");
    User diego = new User();
    diego.setId("user-diego");
    Shelve shelf = new Shelve();
    shelf.setId("shelf-100");
    shelf.setUser(maria);
    shelf.setName("Sci-Fi");
    when(shelveRepository.findById("shelf-100")).thenReturn(java.util.Optional.of(shelf));

    assertThatThrownBy(() -> shelfService.renameShelf(diego, "shelf-100", "Diego's Shelf"))
        .isInstanceOf(ApiException.class)
        .extracting(exception -> ((ApiException) exception).getErrorCode())
        .isEqualTo(ErrorCode.NOT_AUTHENTICATED);

    verify(shelveRepository, never()).save(any(Shelve.class));
  }
}
