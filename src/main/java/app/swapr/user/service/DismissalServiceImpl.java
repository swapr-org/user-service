package app.swapr.user.service;

import app.swapr.user.dto.DismissalResponse;
import app.swapr.user.dto.DismissalsPage;
import app.swapr.user.dto.DismissedListingIds;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class DismissalServiceImpl implements DismissalService {

  private static final int DEFAULT_RADIUS_KM = 25;
  private static final int PAGE_SIZE = 20;
  private static final String SEPARATOR = "|";

  private final DismissalRepository dismissalRepository;
  private final ProfileRepository profileRepository;

  DismissalServiceImpl(DismissalRepository dismissalRepository, ProfileRepository profileRepository) {
    this.dismissalRepository = dismissalRepository;
    this.profileRepository = profileRepository;
  }

  @Override
  public void dismiss(UUID userId, String listingId) throws ValidationException {
    UUID listing = parse(listingId, "listingId");
    profileRepository.insertIfAbsent(userId, DEFAULT_RADIUS_KM);
    dismissalRepository.insertIfAbsent(userId, listing);
  }

  @Override
  public void undo(UUID userId, String listingId) throws ValidationException {
    dismissalRepository.deleteByUserAndListing(userId, parse(listingId, "listingId"));
  }

  @Override
  @Transactional(readOnly = true)
  public DismissalsPage list(UUID userId, String cursor) throws ValidationException {
    List<Dismissal> rows;
    if (cursor == null) {
      rows = dismissalRepository.firstPage(userId, PAGE_SIZE + 1);
    } else {
      Position after = decode(cursor);
      rows = dismissalRepository.pageAfter(userId, after.dismissedAt(), after.listingId(), PAGE_SIZE + 1);
    }
    List<Dismissal> page = rows.size() > PAGE_SIZE ? rows.subList(0, PAGE_SIZE) : rows;
    String nextCursor = rows.size() > PAGE_SIZE ? encode(page.get(PAGE_SIZE - 1)) : null;
    return new DismissalsPage(
        page.stream().map(row -> new DismissalResponse(row.listingId(), row.dismissedAt())).toList(),
        nextCursor);
  }

  @Override
  @Transactional(readOnly = true)
  public DismissedListingIds listingIds(String userId) throws ValidationException {
    return new DismissedListingIds(dismissalRepository.findListingIds(parse(userId, "userId")));
  }

  private record Position(Instant dismissedAt, UUID listingId) {
  }

  private static String encode(Dismissal row) {
    String text = row.dismissedAt() + SEPARATOR + row.listingId();
    return Base64.getUrlEncoder().withoutPadding().encodeToString(text.getBytes(StandardCharsets.UTF_8));
  }

  private static Position decode(String cursor) throws ValidationException {
    try {
      String text = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
      int separator = text.indexOf(SEPARATOR);
      return new Position(Instant.parse(text.substring(0, separator)),
          UUID.fromString(text.substring(separator + 1)));
    } catch (RuntimeException e) {
      throw invalid("cursor");
    }
  }

  private static UUID parse(String raw, String field) throws ValidationException {
    try {
      return UUID.fromString(raw);
    } catch (IllegalArgumentException e) {
      throw invalid(field);
    }
  }

  private static ValidationException invalid(String field) {
    return new ValidationException(List.of(new FieldError(field, "is malformed")));
  }
}
