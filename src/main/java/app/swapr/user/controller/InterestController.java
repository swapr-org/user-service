package app.swapr.user.controller;

import app.swapr.user.dto.InterestsResponse;
import app.swapr.user.dto.ReplaceInterestsRequest;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.service.InterestService;
import java.security.Principal;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users/me/interests")
class InterestController {

  private final InterestService interestService;

  InterestController(InterestService interestService) {
    this.interestService = interestService;
  }

  @GetMapping
  InterestsResponse find(Principal principal) {
    return interestService.find(userId(principal));
  }

  @PutMapping
  InterestsResponse replace(Principal principal, @RequestBody ReplaceInterestsRequest request)
      throws ValidationException {
    return interestService.replace(userId(principal), request);
  }

  private static UUID userId(Principal principal) {
    return UUID.fromString(principal.getName());
  }
}
