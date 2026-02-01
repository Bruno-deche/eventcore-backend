package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.requests.CategoryRequest;
import it.epicode.eventcore.dto.responses.CategoryResponse;
import it.epicode.eventcore.entities.Category;
import it.epicode.eventcore.exceptions.NotFoundException;
import it.epicode.eventcore.repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service per la gestione delle Category.
 * Contiene mapping Entity <-> DTO.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Costruttore con dependency injection.
     *
     * @param categoryRepository repository category
     */
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Ritorna tutte le categorie.
     *
     * @return lista di CategoryResponse
     */
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    /**
     * Ritorna una categoria per id.
     *
     * @param id id category
     * @return CategoryResponse
     */
    public CategoryResponse getById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category con id " + id + " non trovata"));
        return toResponse(category);
    }

    /**
     * Crea una categoria.
     *
     * @param request input
     * @return category creata
     */
    public CategoryResponse create(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    /**
     * Aggiorna una categoria.
     *
     * @param id id category
     * @param request input
     * @return category aggiornata
     */
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category con id " + id + " non trovata"));
        existing.setName(request.getName());
        Category saved = categoryRepository.save(existing);
        return toResponse(saved);
    }

    /**
     * Elimina una categoria.
     *
     * @param id id category
     */
    public void delete(Long id) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category con id " + id + " non trovata"));
        categoryRepository.delete(existing);
    }

    /**
     * Mapping Entity -> Response DTO.
     *
     * @param category entity
     * @return response
     */
    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
