package app.swapr.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;

/** The composite key of an interest: the user and the category. */
@Embeddable
public record InterestId(
    @Column(name = "user_id") UUID userId,
    @Column(name = "category_id") UUID categoryId) implements Serializable {
}
