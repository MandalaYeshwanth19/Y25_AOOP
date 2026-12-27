
package com.example.backend.dto.feedback.submission;

import java.time.LocalDateTime;
import java.util.List;

public class AdminResponseDetails {

    private Long id;
    private Long formId;
    private Boolean isAnonymous;
    private String respondentName;
    private String formTitle;
    private Long categoryId;
    private String category;
    private Double rating;
    private String sentiment;
    private LocalDateTime submittedAt;
    private List<FeedbackAnswerDetails> answers;

    public AdminResponseDetails() {
    }

    public AdminResponseDetails(
            Long id,
            Long formId,
            Boolean isAnonymous,
            String respondentName,
            String formTitle,
            Long categoryId,
            String category,
            Double rating,
            String sentiment,
            LocalDateTime submittedAt,
            List<FeedbackAnswerDetails> answers
    ) {
        this.id = id;
        this.formId = formId;
        this.isAnonymous = isAnonymous;
        this.respondentName = respondentName;
        this.formTitle = formTitle;
        this.categoryId = categoryId;
        this.category = category;
        this.rating = rating;
        this.sentiment = sentiment;
        this.submittedAt = submittedAt;
        this.answers = answers;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFormId() {
        return formId;
    }

    public void setFormId(Long formId) {
        this.formId = formId;
    }

    public Boolean getIsAnonymous() {
        return isAnonymous;
    }

    public void setIsAnonymous(Boolean anonymous) {
        isAnonymous = anonymous;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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

    public List<FeedbackAnswerDetails> getAnswers() {
        return answers;
    }

    public void setAnswers(List<FeedbackAnswerDetails> answers) {
        this.answers = answers;
    }
}
