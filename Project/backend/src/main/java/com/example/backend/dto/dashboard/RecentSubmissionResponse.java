
package com.example.backend.dto.dashboard;

import java.time.LocalDateTime;

public class RecentSubmissionResponse {

    private Long id;
    private String title;
    private String organizationName;
    private String category;
    private LocalDateTime submittedAt;

    public RecentSubmissionResponse() {
    }

    public RecentSubmissionResponse(
            Long id,
            String title,
            String organizationName,
            String category,
            LocalDateTime submittedAt
    ) {
        this.id = id;
        this.title = title;
        this.organizationName = organizationName;
        this.category = category;
        this.submittedAt = submittedAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
}
