package app.swapr.user.dto;

import java.util.List;

/** One page of dismissals, newest first, with the cursor of the next page or null on the last page. */
public record DismissalsPage(List<DismissalResponse> items, String nextCursor) {
}
