package app.swapr.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;

/** The composite key of a dismissal: the user and the listing. */
@Embeddable
public record DismissalId(
    @Column(name = "user_id") UUID userId,
    @Column(name = "listing_id") UUID listingId) implements Serializable {
}
