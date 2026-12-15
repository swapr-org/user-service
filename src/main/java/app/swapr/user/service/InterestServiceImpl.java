package app.swapr.user.service;

import app.swapr.user.dto.InterestsResponse;
import app.swapr.user.dto.ReplaceInterestsRequest;
import app.swapr.user.exception.FieldError;
import app.swapr.user.exception.ValidationException;
import app.swapr.user.model.Category;
import app.swapr.user.model.Interest;
import app.swapr.user.repository.CategoryRepository;
import app.swapr.user.repository.InterestRepository;
import app.swapr.user.repository.ProfileRepository;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class InterestServiceImpl implements InterestService {

  private static final int DEFAULT_RADIUS_KM = 25;
  private static final int MIN_CATEGORIES = 1;
  private static final String FIELD = "categoryIds";

  private final InterestRepository interestRepository;
  private final CategoryRepository categoryRepository;
  private final ProfileRepository profileRepository;

  InterestServiceImpl(InterestRepository interestRepository, CategoryRepository categoryRepository,
      ProfileRepository profileRepository) {
    this.interestRepository = interestRepository;
    this.categoryRepository = categoryRepository;
    this.profileRepository = profileRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public InterestsResponse find(UUID userId) {
    return response(interestRepository.findByUser(userId).stream().map(Interest::categoryId).toList());
  }

  @Override
  public InterestsResponse replace(UUID userId, ReplaceInterestsRequest request) throws ValidationException {
    Map<UUID, UUID> parents = loadParents();
    Set<UUID> selected = validIds(request.categoryIds(), parents);
    Map<UUID, Double> weights = weights(selected, parents);
    profileRepository.insertIfAbsent(userId, DEFAULT_RADIUS_KM);
    interestRepository.deleteByUser(userId);
    interestRepository.saveAll(weights.entrySet().stream()
        .map(entry -> new Interest(userId, entry.getKey(), entry.getValue()))
        .toList());
    return response(selected);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean hasInterests(UUID userId) {
    return interestRepository.existsByUser(userId);
  }

  private Map<UUID, UUID> loadParents() {
    Map<UUID, UUID> parents = new HashMap<>();
    for (Category category : categoryRepository.findAll()) {
      parents.put(category.id(), category.parentId());
    }
    return parents;
  }

  private static Set<UUID> validIds(List<String> raw, Map<UUID, UUID> parents) {
    if (raw == null) {
      throw invalid("is required");
    }
    if (raw.size() < MIN_CATEGORIES) {
      throw invalid("must contain at least " + MIN_CATEGORIES + " category");
    }
    Set<UUID> ids = new HashSet<>();
    for (String entry : raw) {
      UUID id = parse(entry);
      if (id == null || !parents.containsKey(id)) {
        throw invalid("must contain only IDs of existing categories");
      }
      ids.add(id);
    }
    return ids;
  }

  private static UUID parse(String raw) {
    if (raw == null) {
      return null;
    }
    try {
      return UUID.fromString(raw);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  private static ValidationException invalid(String message) {
    return new ValidationException(List.of(new FieldError(FIELD, message)));
  }

  private static Map<UUID, Double> weights(Set<UUID> selected, Map<UUID, UUID> parents) {
    Set<UUID> withSelectedDescendant = new HashSet<>();
    for (UUID id : selected) {
      for (UUID ancestor = parents.get(id); ancestor != null; ancestor = parents.get(ancestor)) {
        withSelectedDescendant.add(ancestor);
      }
    }
    Map<UUID, Integer> distance = new HashMap<>();
    Map<UUID, Double> weights = new HashMap<>();
    for (UUID id : selected) {
      if (withSelectedDescendant.contains(id)) {
        continue;
      }
      weights.put(id, 1.0);
      int levels = 1;
      for (UUID ancestor = parents.get(id); ancestor != null; ancestor = parents.get(ancestor)) {
        if (selected.contains(ancestor)) {
          distance.merge(ancestor, levels, Math::min);
        }
        levels++;
      }
    }
    distance.forEach((id, levels) -> weights.put(id, Math.pow(0.5, levels)));
    return weights;
  }

  private static InterestsResponse response(Collection<UUID> ids) {
    return new InterestsResponse(List.copyOf(new TreeSet<>(ids)));
  }
}
