package app.swapr.user.dto;

import java.util.List;

/** The body of a request that replaces the user's interests; entries stay strings so bad ones get a field error. */
public record ReplaceInterestsRequest(List<String> categoryIds) {
}
