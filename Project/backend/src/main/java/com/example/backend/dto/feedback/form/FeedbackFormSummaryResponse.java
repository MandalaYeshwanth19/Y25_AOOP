
package com.example.backend.dto.feedback.form;

import java.time.LocalDateTime;

public class FeedbackFormSummaryResponse {

    private Long id;
    private String title;
    private String category;
    private LocalDateTime createdAt;
    private Long responseCount;
    private String status;

    public FeedbackFormSummaryResponse() {
    }

    public FeedbackFormSummaryResponse(
            Long id,
            String title,
            String category,
            LocalDateTime createdAt,
            Long responseCount,
            String status
    ) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.createdAt = createdAt;
        this.responseCount = responseCount;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getResponseCount() {
        return responseCount;
    }

    public String getStatus() {
        return status;
    }
}
