package app.swapr.user.service;

import app.swapr.user.dto.DismissalsPage;
import app.swapr.user.dto.DismissedListingIds;
import app.swapr.user.exception.ValidationException;
import java.util.UUID;

/** Stores and reads the listings a user has dismissed. */
public interface DismissalService {

  /** Dismisses the listing for the user, creating the profile if needed; repeating keeps the first time. */
  void dismiss(UUID userId, String listingId) throws ValidationException;

  /** Removes the dismissal, doing nothing when none exists. */
  void undo(UUID userId, String listingId) throws ValidationException;

  /** Returns one page of the user's dismissals, newest first, starting after the cursor when given. */
  DismissalsPage list(UUID userId, String cursor) throws ValidationException;

  /** Returns every listing ID the user has dismissed, empty for an unknown user. */
  DismissedListingIds listingIds(String userId) throws ValidationException;
}
