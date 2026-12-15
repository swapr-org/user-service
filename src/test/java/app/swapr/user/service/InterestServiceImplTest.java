package app.swapr.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import app.swapr.user.dto.InterestsResponse;
import app.swapr.user.dto.ReplaceInterestsRequest;
import app.swapr.user.exception.FieldError;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.model.Category;
import app.swapr.user.model.Interest;
import app.swapr.user.repository.CategoryRepository;
import app.swapr.user.repository.InterestRepository;
import app.swapr.user.repository.ProfileRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InterestServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID ROOT = id(1);
  private static final UUID CHILD_A = id(2);
  private static final UUID CHILD_B = id(3);
  private static final UUID GRANDCHILD = id(4);
  private static final UUID OTHER_ROOT = id(5);

  @Mock
  private InterestRepository interestRepository;

  @Mock
  private CategoryRepository categoryRepository;

  @Mock
  private ProfileRepository profileRepository;

  private InterestService interestService;

  @BeforeEach
  void setUp() {
    interestService = new InterestServiceImpl(interestRepository, categoryRepository, profileRepository);
  }

  @Test
  void replaceCreatesTheProfileDeletesOldRowsAndSavesTheNewOnesForTheUser() {
    givenTree();

    interestService.replace(USER_ID, request(CHILD_A));

    verify(profileRepository).insertIfAbsent(USER_ID, 25);
    verify(interestRepository).deleteByUser(USER_ID);
    assertThat(saved()).extracting(Interest::userId, Interest::categoryId, Interest::weight)
        .containsExactly(org.assertj.core.groups.Tuple.tuple(USER_ID, CHILD_A, 1.0));
  }

  @Test
  void replaceReturnsSortedIdsWithoutDuplicates() {
    givenTree();

    InterestsResponse response = interestService.replace(USER_ID, request(OTHER_ROOT, CHILD_A, OTHER_ROOT, ROOT));

    assertThat(response.categoryIds()).containsExactly(ROOT, CHILD_A, OTHER_ROOT);
    assertThat(saved()).hasSize(3);
  }

  @Test
  void singleSelectedNodeWeighsOne() {
    givenTree();

    interestService.replace(USER_ID, request(ROOT));

    assertThat(weights()).containsExactlyInAnyOrderEntriesOf(Map.of(ROOT, 1.0));
  }

  @Test
  void ancestorsWeighHalfPerLevelAboveTheSelectedDescendant() {
    givenTree();

    interestService.replace(USER_ID, request(ROOT, CHILD_B, GRANDCHILD));

    assertThat(weights()).containsExactlyInAnyOrderEntriesOf(Map.of(ROOT, 0.25, CHILD_B, 0.5, GRANDCHILD, 1.0));
  }

  @Test
  void branchingSelectionUsesTheNearestSelectedNodeWithoutSelectedDescendants() {
    givenTree();

    interestService.replace(USER_ID, request(ROOT, CHILD_A, CHILD_B, GRANDCHILD));

    assertThat(weights()).containsExactlyInAnyOrderEntriesOf(
        Map.of(ROOT, 0.5, CHILD_A, 1.0, CHILD_B, 0.5, GRANDCHILD, 1.0));
  }

  @Test
  void unselectedLevelBetweenSelectedNodesStillCountsAsLevel() {
    givenTree();

    interestService.replace(USER_ID, request(ROOT, GRANDCHILD));

    assertThat(weights()).containsExactlyInAnyOrderEntriesOf(Map.of(ROOT, 0.25, GRANDCHILD, 1.0));
  }

  @Test
  void rejectsMissingCategoryIds() {
    givenTree();

    assertRejected(new ReplaceInterestsRequest(null), "is required");
  }

  @Test
  void rejectsEmptyCategoryIds() {
    givenTree();

    assertRejected(new ReplaceInterestsRequest(List.of()), "must contain at least 1 category");
  }

  @ParameterizedTest
  @ValueSource(strings = {"not-a-uuid", "00000000-0000-0000-0000-0000000000ff"})
  void rejectsMalformedOrUnknownIds(String entry) {
    givenTree();

    assertRejected(new ReplaceInterestsRequest(List.of(ROOT.toString(), entry)),
        "must contain only IDs of existing categories");
  }

  @Test
  void rejectsNullEntry() {
    givenTree();

    assertRejected(new ReplaceInterestsRequest(Arrays.asList(ROOT.toString(), null)),
        "must contain only IDs of existing categories");
  }

  @Test
  void findReturnsStoredIdsSorted() {
    when(interestRepository.findByUser(USER_ID))
        .thenReturn(List.of(new Interest(USER_ID, CHILD_A, 1.0), new Interest(USER_ID, ROOT, 0.5)));

    assertThat(interestService.find(USER_ID).categoryIds()).containsExactly(ROOT, CHILD_A);
  }

  @Test
  void findReturnsEmptyWhenNothingIsStored() {
    when(interestRepository.findByUser(USER_ID)).thenReturn(List.of());

    assertThat(interestService.find(USER_ID)).isEqualTo(new InterestsResponse(List.of()));
  }

  @Test
  void hasInterestsReportsWhetherAnyAreStored() {
    when(interestRepository.existsByUser(USER_ID)).thenReturn(true);

    assertThat(interestService.hasInterests(USER_ID)).isTrue();
    assertThat(interestService.hasInterests(UUID.randomUUID())).isFalse();
  }

  private void assertRejected(ReplaceInterestsRequest request, String message) {
    assertThatThrownBy(() -> interestService.replace(USER_ID, request))
        .isInstanceOf(ValidationException.class)
        .extracting(e -> ((ValidationException) e).errors())
        .isEqualTo(List.of(new FieldError("categoryIds", message)));
  }

  private void givenTree() {
    when(categoryRepository.findAll()).thenReturn(List.of(
        new Category(ROOT, null, "Root", 1),
        new Category(CHILD_A, ROOT, "A", 1),
        new Category(CHILD_B, ROOT, "B", 2),
        new Category(GRANDCHILD, CHILD_B, "G", 1),
        new Category(OTHER_ROOT, null, "Other", 2)));
  }

  private static ReplaceInterestsRequest request(UUID... ids) {
    return new ReplaceInterestsRequest(Arrays.stream(ids).map(UUID::toString).toList());
  }

  @SuppressWarnings("unchecked")
  private List<Interest> saved() {
    ArgumentCaptor<Iterable<Interest>> captor = ArgumentCaptor.forClass(Iterable.class);
    verify(interestRepository).saveAll(captor.capture());
    List<Interest> interests = new ArrayList<>();
    captor.getValue().forEach(interests::add);
    return interests;
  }

  private Map<UUID, Double> weights() {
    return saved().stream().collect(Collectors.toMap(Interest::categoryId, Interest::weight));
  }

  private static UUID id(int n) {
    return new UUID(0, n);
  }
}
