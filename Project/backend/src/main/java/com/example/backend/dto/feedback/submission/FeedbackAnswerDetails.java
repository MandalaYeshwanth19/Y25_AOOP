
package com.example.backend.dto.feedback.submission;

public class FeedbackAnswerDetails {

    private Long id;
    private Long questionId;
    private String question;
    private String questionType;
    private String answer;

    public FeedbackAnswerDetails() {
    }

    public FeedbackAnswerDetails(
            Long id,
            Long questionId,
            String question,
            String questionType,
            String answer
    ) {
        this.id = id;
        this.questionId = questionId;
        this.question = question;
        this.questionType = questionType;
        this.answer = answer;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getQuestionType() {
        return questionType;
    }

    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}
