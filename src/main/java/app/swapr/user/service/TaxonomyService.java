package app.swapr.user.service;

import app.swapr.user.dto.CategoryNode;
import java.util.List;

/** Serves the fixed category taxonomy. */
public interface TaxonomyService {

  /** Returns the root categories in display order, each with its descendants nested. */
  List<CategoryNode> tree();
}
