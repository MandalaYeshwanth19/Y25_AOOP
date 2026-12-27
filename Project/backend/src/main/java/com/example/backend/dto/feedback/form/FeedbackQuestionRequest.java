
package com.example.backend.dto.feedback.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class FeedbackQuestionRequest {

    private Long id;

    @NotBlank(message = "Question text is required")
    @Size(max = 1000, message = "Question cannot exceed 1000 characters")
    private String prompt;

    @NotBlank(message = "Question type is required")
    private String type;

    @NotNull(message = "Required setting must be provided")
    private Boolean required;

    private List<String> options;

    @NotNull(message = "Question order is required")
    private Integer order;

    public FeedbackQuestionRequest() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Boolean getRequired() {
        return required;
    }

    public void setRequired(Boolean required) {
        this.required = required;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }
}
