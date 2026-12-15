package app.swapr.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import app.swapr.user.dto.DismissalsPage;
import app.swapr.user.exception.FieldError;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.model.Dismissal;
import app.swapr.user.repository.DismissalRepository;
import app.swapr.user.repository.ProfileRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DismissalServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID LISTING_ID = UUID.randomUUID();
  private static final Instant BASE = Instant.parse("2026-01-01T00:00:00.123456Z");

  @Mock
  private DismissalRepository dismissalRepository;

  @Mock
  private ProfileRepository profileRepository;

  private DismissalService dismissalService;

  @BeforeEach
  void setUp() {
    dismissalService = new DismissalServiceImpl(dismissalRepository, profileRepository);
  }

  @Test
  void dismissCreatesTheProfileIfAbsentThenInsertsTheParsedIds() throws ValidationException {
    dismissalService.dismiss(USER_ID, LISTING_ID.toString());

    verify(profileRepository).insertIfAbsent(USER_ID, 25);
    verify(dismissalRepository).insertIfAbsent(USER_ID, LISTING_ID);
  }

  @Test
  void dismissRejectsMalformedListingIdWithoutWriting() {
    assertInvalid(() -> dismissalService.dismiss(USER_ID, "nope"), "listingId");

    verifyNoInteractions(profileRepository, dismissalRepository);
  }

  @Test
  void undoDeletesTheParsedIds() throws ValidationException {
    dismissalService.undo(USER_ID, LISTING_ID.toString());

    verify(dismissalRepository).deleteByUserAndListing(USER_ID, LISTING_ID);
  }

  @Test
  void undoRejectsMalformedListingIdWithoutDeleting() {
    assertInvalid(() -> dismissalService.undo(USER_ID, "nope"), "listingId");

    verifyNoInteractions(dismissalRepository);
  }

  @Test
  void listWithoutCursorFetchesFirstPageWithLimitTwentyOne() throws ValidationException {
    when(dismissalRepository.firstPage(USER_ID, 21)).thenReturn(List.of());

    DismissalsPage page = dismissalService.list(USER_ID, null);

    assertThat(page.items()).isEmpty();
    assertThat(page.nextCursor()).isNull();
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 19, 20})
  void listReturnsEveryRowAndNoCursorWhenTheLastPageIsNotOverfull(int rows) throws ValidationException {
    when(dismissalRepository.firstPage(USER_ID, 21)).thenReturn(rows(rows));

    DismissalsPage page = dismissalService.list(USER_ID, null);

    assertThat(page.items()).hasSize(rows);
    assertThat(page.nextCursor()).isNull();
  }

  @Test
  void listMapsRowsToItemsInTheOrderReturned() throws ValidationException {
    when(dismissalRepository.firstPage(USER_ID, 21)).thenReturn(rows(2));

    DismissalsPage page = dismissalService.list(USER_ID, null);

    assertThat(page.items()).extracting("listingId", "dismissedAt")
        .containsExactly(
            tuple(listingId(0), BASE),
            tuple(listingId(1), BASE.minusSeconds(1)));
  }

  @Test
  void listWithTwentyOneRowsReturnsTwentyAndCursorOfTwentiethRow() throws ValidationException {
    List<Dismissal> rows = rows(21);
    when(dismissalRepository.firstPage(USER_ID, 21)).thenReturn(rows);

    DismissalsPage page = dismissalService.list(USER_ID, null);

    assertThat(page.items()).hasSize(20);
    assertThat(page.items().get(19).listingId()).isEqualTo(listingId(19));
    String text = new String(Base64.getUrlDecoder().decode(page.nextCursor()), StandardCharsets.UTF_8);
    assertThat(text).isEqualTo(BASE.minusSeconds(19) + "|" + listingId(19));
    assertThat(page.nextCursor()).doesNotContain("=");
  }

  @Test
  void theNextCursorDecodesToTheKeysetPassedOnTheNextCall() throws ValidationException {
    when(dismissalRepository.firstPage(USER_ID, 21)).thenReturn(rows(21));
    String cursor = dismissalService.list(USER_ID, null).nextCursor();
    when(dismissalRepository.pageAfter(USER_ID, BASE.minusSeconds(19), listingId(19), 21))
        .thenReturn(rows(1));

    DismissalsPage next = dismissalService.list(USER_ID, cursor);

    assertThat(next.items()).hasSize(1);
    assertThat(next.nextCursor()).isNull();
  }

  @ParameterizedTest
  @ValueSource(strings = {"!!!", "bm9zZXBhcmF0b3I", "bm90LWFuLWluc3RhbnR8MTIz"})
  void listRejectsUndecodableCursor(String cursor) {
    assertInvalid(() -> dismissalService.list(USER_ID, cursor), "cursor");
  }

  @Test
  void listRejectsCursorWithMalformedUuid() {
    String cursor = Base64.getUrlEncoder().withoutPadding()
        .encodeToString((BASE + "|nope").getBytes(StandardCharsets.UTF_8));

    assertInvalid(() -> dismissalService.list(USER_ID, cursor), "cursor");
  }

  @Test
  void listingIdsReturnsEveryIdOfTheParsedUser() throws ValidationException {
    when(dismissalRepository.findListingIds(USER_ID)).thenReturn(List.of(LISTING_ID, listingId(1)));

    assertThat(dismissalService.listingIds(USER_ID.toString()).listingIds())
        .containsExactly(LISTING_ID, listingId(1));
  }

  @Test
  void listingIdsIsEmptyWhenTheUserHasNone() throws ValidationException {
    when(dismissalRepository.findListingIds(USER_ID)).thenReturn(List.of());

    assertThat(dismissalService.listingIds(USER_ID.toString()).listingIds()).isEmpty();
  }

  @Test
  void listingIdsRejectsMalformedUserId() {
    assertInvalid(() -> dismissalService.listingIds("nope"), "userId");

    verifyNoInteractions(dismissalRepository);
  }

  private static void assertInvalid(ThrowingCallable call, String field) {
    assertThatThrownBy(call)
        .isInstanceOfSatisfying(ValidationException.class,
            e -> assertThat(e.errors()).extracting(FieldError::field).containsExactly(field));
  }

  private static UUID listingId(int index) {
    return new UUID(0, index + 1);
  }

  private static List<Dismissal> rows(int count) {
    return IntStream.range(0, count)
        .mapToObj(i -> new Dismissal(USER_ID, listingId(i), BASE.minusSeconds(i)))
        .toList();
  }
}
