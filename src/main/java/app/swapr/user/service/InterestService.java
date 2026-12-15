package app.swapr.user.service;

import app.swapr.user.dto.InterestsResponse;
import app.swapr.user.dto.ReplaceInterestsRequest;
import app.swapr.user.exception.ValidationException;
import java.util.UUID;

/** Stores and reads the categories a user is interested in. */
public interface InterestService {

  /** Returns the user's interests, empty when none are stored. */
  InterestsResponse find(UUID userId);

  /** Validates the request and replaces all of the user's interests, creating the profile if needed. */
  InterestsResponse replace(UUID userId, ReplaceInterestsRequest request) throws ValidationException;

  /** Returns whether the user has at least one stored interest. */
  boolean hasInterests(UUID userId);
}
