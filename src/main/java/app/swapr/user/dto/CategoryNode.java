package app.swapr.user.dto;

import java.util.List;
import java.util.UUID;

/** A category in the taxonomy tree, with its children ordered by position. */
public record CategoryNode(UUID id, String name, boolean leaf, List<CategoryNode> children) {
}
