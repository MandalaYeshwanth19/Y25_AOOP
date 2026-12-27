
package com.example.backend.dto.respondent;

public class AvailableFeedbackFormResponse {

    private Long id;
    private String category;
    private Integer estimatedTime;
    private String title;
    private String organizationName;
    private String description;

    public AvailableFeedbackFormResponse() {
    }

    public AvailableFeedbackFormResponse(
            Long id,
            String category,
            Integer estimatedTime,
            String title,
            String organizationName,
            String description
    ) {
        this.id = id;
        this.category = category;
        this.estimatedTime = estimatedTime;
        this.title = title;
        this.organizationName = organizationName;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public Integer getEstimatedTime() {
        return estimatedTime;
    }

    public String getTitle() {
        return title;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getDescription() {
        return description;
    }
}
