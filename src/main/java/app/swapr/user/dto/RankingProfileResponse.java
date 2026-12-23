package app.swapr.user.dto;

import app.swapr.user.model.Interest;
import app.swapr.user.model.Profile;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** What another service needs to rank listings for a user. */
public record RankingProfileResponse(UUID id, LocationResponse location, int radiusKm,
    List<WeightedInterestResponse> interests) {

  /** Returns the profile's data with the user's interests sorted by category ID. */
  public static RankingProfileResponse from(Profile profile, List<Interest> interests) {
    return new RankingProfileResponse(profile.id(), LocationResponse.from(profile.city()), profile.radiusKm(),
        interests.stream()
            .sorted(Comparator.comparing(Interest::categoryId))
            .map(WeightedInterestResponse::from)
            .toList());
  }
}
