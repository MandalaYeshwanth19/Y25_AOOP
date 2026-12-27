
package com.example.backend.dto.feedback.form;

import java.util.List;

public class FeedbackFormDetailsResponse {

    private Long id;
    private String title;
    private String description;
    private String category;
    private Integer estimatedTime;
    private String organizationName;
    private Boolean allowAnonymous;
    private List<FeedbackQuestionResponse> questions;

    public FeedbackFormDetailsResponse() {
    }

    public FeedbackFormDetailsResponse(
            Long id,
            String title,
            String description,
            String category,
            Integer estimatedTime,
            String organizationName,
            Boolean allowAnonymous,
            List<FeedbackQuestionResponse> questions
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.estimatedTime = estimatedTime;
        this.organizationName = organizationName;
        this.allowAnonymous = allowAnonymous;
        this.questions = questions;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public Integer getEstimatedTime() {
        return estimatedTime;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public Boolean getAllowAnonymous() {
        return allowAnonymous;
    }

    public List<FeedbackQuestionResponse> getQuestions() {
        return questions;
    }
}
