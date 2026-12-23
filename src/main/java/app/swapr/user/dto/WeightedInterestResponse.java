package app.swapr.user.dto;

import app.swapr.user.model.Interest;
import java.util.UUID;

/** A category a user is interested in, with its stored weight. */
public record WeightedInterestResponse(UUID categoryId, double weight) {

  /** Returns the interest's category and weight. */
  public static WeightedInterestResponse from(Interest interest) {
    return new WeightedInterestResponse(interest.categoryId(), interest.weight());
  }
}
