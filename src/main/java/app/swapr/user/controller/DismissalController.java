package app.swapr.user.controller;

import app.swapr.user.dto.DismissalsPage;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.service.DismissalService;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users/me/dismissals")
class DismissalController {

  private final DismissalService dismissalService;

  DismissalController(DismissalService dismissalService) {
    this.dismissalService = dismissalService;
  }

  @GetMapping
  DismissalsPage list(Principal principal, @RequestParam(required = false) String cursor)
      throws ValidationException {
    return dismissalService.list(userId(principal), cursor);
  }

  @PutMapping("/{listingId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void dismiss(Principal principal, @PathVariable String listingId) throws ValidationException {
    dismissalService.dismiss(userId(principal), listingId);
  }

  @DeleteMapping("/{listingId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void undo(Principal principal, @PathVariable String listingId) throws ValidationException {
    dismissalService.undo(userId(principal), listingId);
  }

  private static UUID userId(Principal principal) {
    return UUID.fromString(principal.getName());
  }
}
