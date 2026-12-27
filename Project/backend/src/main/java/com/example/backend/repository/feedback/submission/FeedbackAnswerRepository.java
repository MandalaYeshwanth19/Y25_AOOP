
package com.example.backend.repository.feedback.submission;

import com.example.backend.entity.feedback.submission.FeedbackAnswer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackAnswerRepository
        extends JpaRepository<FeedbackAnswer, Long> {

    List<FeedbackAnswer> findBySubmissionId(Long submissionId);

    List<FeedbackAnswer> findByQuestionId(Long questionId);

    long countByQuestionId(Long questionId);

    long countBySubmissionId(Long submissionId);

    @Query("""
            SELECT AVG(CAST(answer.answerText AS double))
            FROM FeedbackAnswer answer
            WHERE answer.submission.feedbackForm.organization.id = :organizationId
            AND answer.question.questionType IN (
                com.example.backend.enums.QuestionType.RATING,
                com.example.backend.enums.QuestionType.RATING_SCALE
            )
            AND answer.answerText IS NOT NULL
            AND answer.answerText <> ''
            """)
    Double calculateAverageRating(
            @Param("organizationId") Long organizationId
    );
}
