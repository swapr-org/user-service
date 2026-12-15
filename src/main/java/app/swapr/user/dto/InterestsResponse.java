package app.swapr.user.dto;

import java.util.List;
import java.util.UUID;

/** The IDs of the categories a user is interested in, sorted and without duplicates. */
public record InterestsResponse(List<UUID> categoryIds) {
}
