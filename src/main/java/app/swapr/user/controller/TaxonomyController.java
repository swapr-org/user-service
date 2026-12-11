package app.swapr.user.controller;

import app.swapr.user.dto.CategoryNode;
import app.swapr.user.service.TaxonomyService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/taxonomy")
class TaxonomyController {

  private final TaxonomyService taxonomyService;

  TaxonomyController(TaxonomyService taxonomyService) {
    this.taxonomyService = taxonomyService;
  }

  @GetMapping
  List<CategoryNode> tree() {
    return taxonomyService.tree();
  }
}
