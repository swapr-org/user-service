package app.swapr.user.service;

import app.swapr.user.dto.RankingProfileResponse;
import app.swapr.user.dto.RankingProfilesResponse;
import app.swapr.user.exception.FieldError;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.model.Interest;
import app.swapr.user.repository.InterestRepository;
import app.swapr.user.repository.ProfileRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class RankingProfileServiceImpl implements RankingProfileService {

  private static final int MAX_IDS = 100;
  private static final String FIELD = "ids";

  private final ProfileRepository profileRepository;
  private final InterestRepository interestRepository;

  RankingProfileServiceImpl(ProfileRepository profileRepository, InterestRepository interestRepository) {
    this.profileRepository = profileRepository;
    this.interestRepository = interestRepository;
  }

  @Override
  public RankingProfilesResponse find(List<String> ids) throws ValidationException {
    Set<UUID> userIds = validIds(ids);
    Map<UUID, List<Interest>> interests = interestRepository.findByUsers(userIds).stream()
        .collect(Collectors.groupingBy(Interest::userId));
    return new RankingProfilesResponse(profileRepository.findWithCityByIds(userIds).stream()
        .map(profile -> RankingProfileResponse.from(profile, interests.getOrDefault(profile.id(), List.of())))
        .toList());
  }

  private static Set<UUID> validIds(List<String> raw) throws ValidationException {
    if (raw == null || raw.isEmpty()) {
      throw invalid("is required");
    }
    Set<UUID> ids = new HashSet<>();
    for (String entry : raw) {
      try {
        ids.add(UUID.fromString(entry));
      } catch (IllegalArgumentException e) {
        throw invalid("must contain only UUIDs");
      }
    }
    if (ids.size() > MAX_IDS) {
      throw invalid("must contain at most " + MAX_IDS + " IDs");
    }
    return ids;
  }

  private static ValidationException invalid(String message) {
    return new ValidationException(List.of(new FieldError(FIELD, message)));
  }
}
