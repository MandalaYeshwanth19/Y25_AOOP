
package com.example.backend.dto.feedback.category;

public class CategoryResponse {

    private Long id;
    private String name;
    private String description;
    private String organizationType;
    private String status;

    public CategoryResponse() {
    }

    public CategoryResponse(
            Long id,
            String name,
            String description,
            String organizationType,
            String status
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.organizationType = organizationType;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getOrganizationType() {
        return organizationType;
    }

    public String getStatus() {
        return status;
    }
}
