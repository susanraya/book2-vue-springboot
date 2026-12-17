package app.model;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Reads and writes Shelve rows; Spring Data implements it. */
public interface ShelveRepository extends JpaRepository<Shelve, String> {

  /** The shelves owned by the given user with the given name (ignoring case). */
  List<Shelve> findByUserIdAndNameIgnoreCase(String userId, String name);

  /** The shelves owned by the given user, oldest first. */
  List<Shelve> findByUserIdOrderByCreatedAtAsc(String userId);
}
