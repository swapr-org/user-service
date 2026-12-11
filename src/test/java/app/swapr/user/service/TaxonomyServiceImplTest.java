package app.swapr.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import app.swapr.user.dto.CategoryNode;
import app.swapr.user.model.Category;
import app.swapr.user.repository.CategoryRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaxonomyServiceImplTest {

  private static final UUID OUTDOORS = UUID.fromString("0e9b4225-67d6-5a56-84e9-9fcf8e4464d5");
  private static final UUID MUSIC = UUID.fromString("5b1f8c3e-1a2b-5c3d-8e4f-000000000004");
  private static final UUID GAMING = UUID.fromString("5b1f8c3e-1a2b-5c3d-8e4f-000000000007");
  private static final UUID CAMPING = UUID.fromString("620afab4-c9f3-5030-8f1b-016d1c23a930");
  private static final UUID CLIMBING = UUID.fromString("d87a58c5-9986-5e7d-9b72-5e597c9c0b0c");
  private static final UUID TENTS = UUID.fromString("8d64a3e0-5230-5e7d-a6d2-9643b1775a22");
  private static final UUID SLEEPING_BAGS = UUID.fromString("f15de3c7-6338-5ba9-9da7-9a4cdb5b0a3c");
  private static final UUID BOULDERING_GEAR = UUID.fromString("29da4654-6335-5625-8f72-24fa03d96697");
  private static final UUID GUITARS = UUID.fromString("5b1f8c3e-1a2b-5c3d-8e4f-000000000041");

  @Mock
  private CategoryRepository categoryRepository;

  private TaxonomyService taxonomyService;

  @BeforeEach
  void setUp() {
    taxonomyService = new TaxonomyServiceImpl(categoryRepository);
  }

  @Test
  void emptyRepositoryGivesEmptyTree() {
    when(categoryRepository.findAll()).thenReturn(List.of());

    assertThat(taxonomyService.tree()).isEmpty();
  }

  @Test
  void parentlessCategoriesAreLeafRootsSortedByPosition() {
    when(categoryRepository.findAll()).thenReturn(List.of(
        new Category(GAMING, null, "Gaming", 7),
        new Category(OUTDOORS, null, "Outdoors", 1),
        new Category(MUSIC, null, "Music", 4)));

    assertThat(taxonomyService.tree()).containsExactly(
        new CategoryNode(OUTDOORS, "Outdoors", true, List.of()),
        new CategoryNode(MUSIC, "Music", true, List.of()),
        new CategoryNode(GAMING, "Gaming", true, List.of()));
  }

  @Test
  void nestsEveryCategoryUnderItsParentSortedByPositionAtEveryLevel() {
    when(categoryRepository.findAll()).thenReturn(List.of(
        new Category(SLEEPING_BAGS, CAMPING, "Sleeping bags", 2),
        new Category(GUITARS, MUSIC, "Guitars and basses", 1),
        new Category(CLIMBING, OUTDOORS, "Climbing", 3),
        new Category(MUSIC, null, "Music", 4),
        new Category(BOULDERING_GEAR, CLIMBING, "Bouldering gear", 1),
        new Category(TENTS, CAMPING, "Tents", 1),
        new Category(OUTDOORS, null, "Outdoors", 1),
        new Category(CAMPING, OUTDOORS, "Camping", 1)));

    assertThat(taxonomyService.tree()).containsExactly(
        new CategoryNode(OUTDOORS, "Outdoors", false, List.of(
            new CategoryNode(CAMPING, "Camping", false, List.of(
                new CategoryNode(TENTS, "Tents", true, List.of()),
                new CategoryNode(SLEEPING_BAGS, "Sleeping bags", true, List.of()))),
            new CategoryNode(CLIMBING, "Climbing", false, List.of(
                new CategoryNode(BOULDERING_GEAR, "Bouldering gear", true, List.of()))))),
        new CategoryNode(MUSIC, "Music", false, List.of(
            new CategoryNode(GUITARS, "Guitars and basses", true, List.of()))));
  }
}
