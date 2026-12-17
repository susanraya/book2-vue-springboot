package app.shelf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import app.model.Shelve;
import app.model.User;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests for {@link ShelfController}'s shelf list handler (US-008.1). */
class ShelfControllerTest {

  private static Shelve shelf(String id, User user, String name) {
    Shelve shelve = new Shelve();
    shelve.setId(id);
    shelve.setUser(user);
    shelve.setName(name);
    shelve.setCreatedAt(LocalDateTime.now());
    return shelve;
  }

  @Test
  void testAc016ReturnsOnlyTheSignedInUsersOwnShelves() {
    ShelfService shelfService = mock(ShelfService.class);
    ShelfController controller = new ShelfController(shelfService);

    User alice = new User();
    alice.setId("user-alice");
    when(shelfService.listShelves(any(User.class)))
        .thenReturn(List.of(shelf("shelf-1", alice, "Fiction"), shelf("shelf-2", alice, "Sci-Fi")));

    List<ShelfResponse> result = controller.getApiShelves(alice);

    assertThat(result)
        .containsExactly(
            new ShelfResponse("shelf-1", "Fiction"), new ShelfResponse("shelf-2", "Sci-Fi"));
    assertThat(result).extracting(ShelfResponse::name).doesNotContain("Cookbooks");
  }

  @Test
  void testAc017ReturnsAnEmptyListForAUserWithNoShelves() {
    ShelfService shelfService = mock(ShelfService.class);
    ShelfController controller = new ShelfController(shelfService);

    User carol = new User();
    carol.setId("user-carol");
    when(shelfService.listShelves(any(User.class))).thenReturn(List.of());

    List<ShelfResponse> result = controller.getApiShelves(carol);

    assertThat(result).isEmpty();
  }
}
