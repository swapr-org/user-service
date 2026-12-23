package app.swapr.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import app.swapr.user.dto.LocationResponse;
import app.swapr.user.dto.RankingProfileResponse;
import app.swapr.user.dto.WeightedInterestResponse;
import app.swapr.user.exception.FieldError;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.model.City;
import app.swapr.user.model.Interest;
import app.swapr.user.model.Profile;
import app.swapr.user.repository.InterestRepository;
import app.swapr.user.repository.ProfileRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RankingProfileServiceImplTest {

  private static final UUID USER_ID = new UUID(0, 1);
  private static final UUID CATEGORY_ID = new UUID(0, 10);
  private static final City ZURICH =
      new City(UUID.randomUUID(), "Zürich", "Zurich", "CH", 47.36667, 8.55);

  @Mock
  private ProfileRepository profileRepository;

  @Mock
  private InterestRepository interestRepository;

  private RankingProfileService rankingProfileService;

  @BeforeEach
  void setUp() {
    rankingProfileService = new RankingProfileServiceImpl(profileRepository, interestRepository);
  }

  @Test
  void findMapsTheLocationRadiusAndWeights() {
    when(profileRepository.findWithCityByIds(Set.of(USER_ID))).thenReturn(List.of(profile(USER_ID, ZURICH, 40)));
    when(interestRepository.findByUsers(Set.of(USER_ID)))
        .thenReturn(List.of(new Interest(USER_ID, CATEGORY_ID, 0.5)));

    List<RankingProfileResponse> users = rankingProfileService.find(List.of(USER_ID.toString())).users();

    assertThat(users).containsExactly(new RankingProfileResponse(USER_ID, new LocationResponse(47.36667, 8.55), 40,
        List.of(new WeightedInterestResponse(CATEGORY_ID, 0.5))));
  }

  @Test
  void findGivesEachUserTheirOwnInterestsSortedByCategoryId() {
    UUID other = new UUID(0, 2);
    Set<UUID> both = Set.of(USER_ID, other);
    when(profileRepository.findWithCityByIds(both))
        .thenReturn(List.of(profile(USER_ID, ZURICH, 40), profile(other, ZURICH, 10)));
    when(interestRepository.findByUsers(both)).thenReturn(List.of(
        new Interest(USER_ID, new UUID(0, 12), 1.0),
        new Interest(other, new UUID(0, 11), 0.25),
        new Interest(USER_ID, new UUID(0, 10), 0.5)));

    List<RankingProfileResponse> users =
        rankingProfileService.find(List.of(USER_ID.toString(), other.toString())).users();

    assertThat(users).extracting(RankingProfileResponse::id, RankingProfileResponse::interests)
        .containsExactlyInAnyOrder(
            tuple(USER_ID, List.of(new WeightedInterestResponse(new UUID(0, 10), 0.5),
                new WeightedInterestResponse(new UUID(0, 12), 1.0))),
            tuple(other, List.of(new WeightedInterestResponse(new UUID(0, 11), 0.25))));
  }

  @Test
  void findGivesNullLocationAndNoInterestsForBareProfileAndLeavesOutUnknownIds() {
    Set<UUID> both = Set.of(USER_ID, new UUID(0, 99));
    when(profileRepository.findWithCityByIds(both)).thenReturn(List.of(profile(USER_ID, null, 25)));
    when(interestRepository.findByUsers(both)).thenReturn(List.of());

    List<RankingProfileResponse> users =
        rankingProfileService.find(List.of(USER_ID.toString(), new UUID(0, 99).toString())).users();

    assertThat(users).containsExactly(new RankingProfileResponse(USER_ID, null, 25, List.of()));
  }

  @ParameterizedTest
  @NullAndEmptySource
  void findRequiresIds(List<String> ids) {
    assertInvalid(ids, "is required");
  }

  @ParameterizedTest
  @ValueSource(strings = {"nope", ""})
  void findRejectsAnyEntryThatIsNotUuid(String entry) {
    assertInvalid(List.of(USER_ID.toString(), entry), "must contain only UUIDs");
  }

  @Test
  void findReportsMalformedEntryBeforeTooManyIds() {
    List<String> ids = new ArrayList<>(ids(101));
    ids.add("nope");

    assertInvalid(ids, "must contain only UUIDs");
  }

  @Test
  void findRejectsMoreThanOneHundredIds() {
    assertInvalid(ids(101), "must contain at most 100 IDs");
  }

  @Test
  void findCountsAndLoadsOneHundredDistinctIdsAfterDroppingDuplicates() throws ValidationException {
    List<String> ids = new ArrayList<>(ids(100));
    ids.add(ids.getFirst());
    Set<UUID> distinct = ids.stream().map(UUID::fromString).collect(Collectors.toSet());

    assertThat(rankingProfileService.find(ids).users()).isEmpty();

    verify(profileRepository).findWithCityByIds(distinct);
    verify(interestRepository).findByUsers(distinct);
  }

  private void assertInvalid(List<String> ids, String message) {
    assertThatThrownBy(() -> rankingProfileService.find(ids))
        .isInstanceOfSatisfying(ValidationException.class,
            e -> assertThat(e.errors()).containsExactly(new FieldError("ids", message)));
    verifyNoInteractions(profileRepository, interestRepository);
  }

  private static List<String> ids(int count) {
    return IntStream.range(0, count).mapToObj(i -> new UUID(1, i).toString()).toList();
  }

  private static Profile profile(UUID id, City city, int radiusKm) {
    return new Profile(id, "Name", city, radiusKm, Instant.parse("2026-01-01T00:00:00Z"));
  }
}
