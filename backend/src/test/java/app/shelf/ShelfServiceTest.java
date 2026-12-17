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
}
