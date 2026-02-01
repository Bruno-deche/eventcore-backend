package it.epicode.eventcore.dto.responses;

/**
 * DTO di output per una Category.
 */
public class CategoryResponse {

    private Long id;
    private String name;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public CategoryResponse() {
    }

    public CategoryResponse(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }
}
