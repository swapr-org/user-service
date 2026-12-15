package app.swapr.user.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

/** A category a user is interested in, with the weight the feed ranks it by. */
@Entity
@Table(name = "interests")
public class Interest {

  @EmbeddedId
  private InterestId id;

  private double weight;

  Interest() {
  }

  /** Creates an interest of the user in the category with the given weight. */
  public Interest(UUID userId, UUID categoryId, double weight) {
    this.id = new InterestId(userId, categoryId);
    this.weight = weight;
  }

  /** Returns the user's ID. */
  public UUID userId() {
    return id.userId();
  }

  /** Returns the category's ID. */
  public UUID categoryId() {
    return id.categoryId();
  }

  /** Returns the weight. */
  public double weight() {
    return weight;
  }
}
