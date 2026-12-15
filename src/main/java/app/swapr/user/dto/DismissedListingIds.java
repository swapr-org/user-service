package app.swapr.user.dto;

import java.util.List;
import java.util.UUID;

/** The IDs of every listing a user has dismissed. */
public record DismissedListingIds(List<UUID> listingIds) {
}
