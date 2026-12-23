package app.swapr.user.repository;

import app.swapr.user.model.Interest;
import app.swapr.user.model.InterestId;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** The stored user interests. */
public interface InterestRepository extends JpaRepository<Interest, InterestId> {

  /** Returns every interest of the user. */
  @Query("SELECT i FROM Interest i WHERE i.id.userId = :userId")
  List<Interest> findByUser(@Param("userId") UUID userId);

  /** Returns every interest of all the users. */
  @Query("SELECT i FROM Interest i WHERE i.id.userId IN :userIds")
  List<Interest> findByUsers(@Param("userIds") Collection<UUID> userIds);

  /** Deletes every interest of the user. */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("DELETE FROM Interest i WHERE i.id.userId = :userId")
  void deleteByUser(@Param("userId") UUID userId);

  /** Returns whether the user has any interest. */
  @Query("SELECT COUNT(i) > 0 FROM Interest i WHERE i.id.userId = :userId")
  boolean existsByUser(@Param("userId") UUID userId);
}
