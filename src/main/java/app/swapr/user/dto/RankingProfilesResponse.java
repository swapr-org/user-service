package app.swapr.user.dto;

import java.util.List;

/** The ranking data of the requested users that have a profile, in no particular order. */
public record RankingProfilesResponse(List<RankingProfileResponse> users) {
}
