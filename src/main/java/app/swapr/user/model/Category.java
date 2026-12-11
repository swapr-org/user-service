package app.swapr.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** A category in the fixed taxonomy tree that interests and listings refer to. */
@Entity
@Table(name = "categories")
public class Category {

  @Id
  private UUID id;

  @Column(name = "parent_id")
  private UUID parentId;

  private String name;

  private int position;

  Category() {
  }

  /** Creates a category with the given details. */
  public Category(UUID id, UUID parentId, String name, int position) {
    this.id = id;
    this.parentId = parentId;
    this.name = name;
    this.position = position;
  }

  /** Returns the category's ID. */
  public UUID id() {
    return id;
  }

  /** Returns the parent category's ID, or null for a root. */
  public UUID parentId() {
    return parentId;
  }

  /** Returns the display name. */
  public String name() {
    return name;
  }

  /** Returns the display order among siblings. */
  public int position() {
    return position;
  }
}
