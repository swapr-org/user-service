package app.swapr.user.repository;

import app.swapr.user.model.Dismissal;
import app.swapr.user.model.DismissalId;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** The stored dismissals. */
public interface DismissalRepository extends JpaRepository<Dismissal, DismissalId> {

  /** Inserts a dismissal timestamped by the database, doing nothing when it already exists. */
  @Modifying
  @Query(nativeQuery = true, value =
      """
      INSERT INTO dismissals (user_id, listing_id) VALUES (:userId, :listingId)
      ON CONFLICT (user_id, listing_id) DO NOTHING
      """)
  void insertIfAbsent(@Param("userId") UUID userId, @Param("listingId") UUID listingId);

  /** Deletes the dismissal, doing nothing when none exists. */
  @Modifying
  @Query("DELETE FROM Dismissal d WHERE d.id.userId = :userId AND d.id.listingId = :listingId")
  void deleteByUserAndListing(@Param("userId") UUID userId, @Param("listingId") UUID listingId);

  /** Returns up to {@code limit} dismissals of the user, newest first. */
  @Query(nativeQuery = true, value =
      """
      SELECT * FROM dismissals WHERE user_id = :userId
      ORDER BY dismissed_at DESC, listing_id DESC
      LIMIT :limit
      """)
  List<Dismissal> firstPage(@Param("userId") UUID userId, @Param("limit") int limit);

  /** Returns up to {@code limit} dismissals of the user that come strictly after the position, newest first. */
  @Query(nativeQuery = true, value =
      """
      SELECT * FROM dismissals WHERE user_id = :userId
        AND (dismissed_at, listing_id) < (:dismissedAt, :listingId)
      ORDER BY dismissed_at DESC, listing_id DESC
      LIMIT :limit
      """)
  List<Dismissal> pageAfter(@Param("userId") UUID userId, @Param("dismissedAt") Instant dismissedAt,
      @Param("listingId") UUID listingId, @Param("limit") int limit);

  /** Returns the listing IDs of every dismissal of the user, in any order. */
  @Query("SELECT d.id.listingId FROM Dismissal d WHERE d.id.userId = :userId")
  List<UUID> findListingIds(@Param("userId") UUID userId);
}
