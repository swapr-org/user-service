package app.swapr.user.repository;

import app.swapr.user.model.Category;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** The stored taxonomy categories. */
public interface CategoryRepository extends JpaRepository<Category, UUID> {
}
