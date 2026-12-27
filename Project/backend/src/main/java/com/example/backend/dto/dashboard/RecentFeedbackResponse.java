
package com.example.backend.dto.dashboard;

import java.time.LocalDateTime;

public class RecentFeedbackResponse {

    private Long id;
    private Boolean isAnonymous;
    private String respondentName;
    private String formTitle;
    private String category;
    private Double rating;
    private String sentiment;
    private LocalDateTime submittedAt;

    public RecentFeedbackResponse() {
    }

    public RecentFeedbackResponse(
            Long id,
            Boolean isAnonymous,
            String respondentName,
            String formTitle,
            String category,
            Double rating,
            String sentiment,
            LocalDateTime submittedAt
    ) {
        this.id = id;
        this.isAnonymous = isAnonymous;
        this.respondentName = respondentName;
        this.formTitle = formTitle;
        this.category = category;
        this.rating = rating;
        this.sentiment = sentiment;
        this.submittedAt = submittedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getIsAnonymous() {
        return isAnonymous;
    }

    public void setIsAnonymous(Boolean isAnonymous) {
        this.isAnonymous = isAnonymous;
    }

    public String getRespondentName() {
        return respondentName;
    }

    public void setRespondentName(String respondentName) {
        this.respondentName = respondentName;
    }

    public String getFormTitle() {
        return formTitle;
    }

    public void setFormTitle(String formTitle) {
        this.formTitle = formTitle;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}
