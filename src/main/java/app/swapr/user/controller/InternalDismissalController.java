package app.swapr.user.controller;

import app.swapr.user.dto.DismissedListingIds;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.service.DismissalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/users/{userId}/dismissals")
class InternalDismissalController {

  private final DismissalService dismissalService;

  InternalDismissalController(DismissalService dismissalService) {
    this.dismissalService = dismissalService;
  }

  @GetMapping
  DismissedListingIds listingIds(@PathVariable String userId) throws ValidationException {
    return dismissalService.listingIds(userId);
  }
}
