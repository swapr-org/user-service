package app.swapr.user.service;

import app.swapr.user.dto.RankingProfilesResponse;
import app.swapr.user.exception.ValidationException;
import java.util.List;

/** Reads what another service needs to rank listings for users. */
public interface RankingProfileService {

  /** Returns the ranking data of every given user that has a profile, leaving out unknown IDs. */
  RankingProfilesResponse find(List<String> ids) throws ValidationException;
}
