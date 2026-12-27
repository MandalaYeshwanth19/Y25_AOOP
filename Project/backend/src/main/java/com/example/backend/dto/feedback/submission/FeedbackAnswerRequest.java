
package com.example.backend.dto.feedback.submission;

public class FeedbackAnswerRequest {

    private Long questionId;
    private String answerText;

    public FeedbackAnswerRequest() {
    }

    public FeedbackAnswerRequest(Long questionId, String answerText) {
        this.questionId = questionId;
        this.answerText = answerText;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }
}
