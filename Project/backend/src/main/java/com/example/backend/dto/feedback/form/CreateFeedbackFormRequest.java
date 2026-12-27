
package com.example.backend.dto.feedback.form;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CreateFeedbackFormRequest {

    @NotBlank(message = "Form title is required")
    @Size(max = 255, message = "Form title cannot exceed 255 characters")
    private String title;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotBlank(message = "Form description is required")
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @NotBlank(message = "Status is required")
    private String status;

    @Valid
    private List<FeedbackQuestionRequest> questions;

    public CreateFeedbackFormRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<FeedbackQuestionRequest> getQuestions() {
        return questions;
    }

    public void setQuestions(List<FeedbackQuestionRequest> questions) {
        this.questions = questions;
    }
}
