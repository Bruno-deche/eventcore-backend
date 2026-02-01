package it.epicode.eventcore.repositories;

import it.epicode.eventcore.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la gestione delle Category.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
