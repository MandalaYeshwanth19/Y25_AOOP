
package com.example.backend.dto.feedback.form;

import com.example.backend.enums.QuestionType;

import java.util.List;

public class FeedbackQuestionResponse {

    private Long id;
    private String questionText;
    private QuestionType questionType;
    private Boolean required;
    private Integer displayOrder;
    private List<String> options;

    public FeedbackQuestionResponse() {
    }

    public FeedbackQuestionResponse(
            Long id,
            String questionText,
            QuestionType questionType,
            Boolean required,
            Integer displayOrder,
            List<String> options
    ) {
        this.id = id;
        this.questionText = questionText;
        this.questionType = questionType;
        this.required = required;
        this.displayOrder = displayOrder;
        this.options = options;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    public Boolean getRequired() {
        return required;
    }

    public void setRequired(Boolean required) {
        this.required = required;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }
}
