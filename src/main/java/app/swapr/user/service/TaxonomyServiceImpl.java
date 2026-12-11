package app.swapr.user.service;

import app.swapr.user.dto.CategoryNode;
import app.swapr.user.model.Category;
import app.swapr.user.repository.CategoryRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class TaxonomyServiceImpl implements TaxonomyService {

  private final CategoryRepository categoryRepository;

  TaxonomyServiceImpl(CategoryRepository categoryRepository) {
    this.categoryRepository = categoryRepository;
  }

  @Override
  public List<CategoryNode> tree() {
    Map<UUID, List<Category>> childrenByParentId = new HashMap<>();
    for (Category category : categoryRepository.findAll()) {
      childrenByParentId.computeIfAbsent(category.parentId(), parentId -> new ArrayList<>()).add(category);
    }
    return nodes(null, childrenByParentId);
  }

  private static List<CategoryNode> nodes(UUID parentId, Map<UUID, List<Category>> childrenByParentId) {
    return childrenByParentId.getOrDefault(parentId, List.of()).stream()
        .sorted(Comparator.comparingInt(Category::position))
        .map(category -> {
          List<CategoryNode> children = nodes(category.id(), childrenByParentId);
          return new CategoryNode(category.id(), category.name(), children.isEmpty(), children);
        })
        .toList();
  }
}
