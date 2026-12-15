package app.swapr.user.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** A listing a user has dismissed from their feed. */
@Entity
@Table(name = "dismissals")
public class Dismissal {

  @EmbeddedId
  private DismissalId id;

  private Instant dismissedAt;

  Dismissal() {
  }

  /** Creates a dismissal of the listing by the user at the given time. */
  public Dismissal(UUID userId, UUID listingId, Instant dismissedAt) {
    this.id = new DismissalId(userId, listingId);
    this.dismissedAt = dismissedAt;
  }

  /** Returns the user's ID. */
  public UUID userId() {
    return id.userId();
  }

  /** Returns the listing's ID. */
  public UUID listingId() {
    return id.listingId();
  }

  /** Returns when the listing was first dismissed. */
  public Instant dismissedAt() {
    return dismissedAt;
  }
}
