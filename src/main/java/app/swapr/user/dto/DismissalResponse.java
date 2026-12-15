package app.swapr.user.dto;

import java.time.Instant;
import java.util.UUID;

/** A dismissed listing and when it was first dismissed. */
public record DismissalResponse(UUID listingId, Instant dismissedAt) {
}
