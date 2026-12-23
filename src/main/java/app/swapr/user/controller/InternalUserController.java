package app.swapr.user.controller;

import app.swapr.user.dto.RankingProfilesResponse;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.service.RankingProfileService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/users")
class InternalUserController {

  private final RankingProfileService rankingProfileService;

  InternalUserController(RankingProfileService rankingProfileService) {
    this.rankingProfileService = rankingProfileService;
  }

  @GetMapping
  RankingProfilesResponse rankingProfiles(@RequestParam(required = false) List<String> ids)
      throws ValidationException {
    return rankingProfileService.find(ids);
  }
}
