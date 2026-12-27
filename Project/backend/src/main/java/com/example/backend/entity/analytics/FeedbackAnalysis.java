
package com.example.backend.entity.analytics;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.feedback.category.FeedbackCategory;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "feedback_analyses")
public class FeedbackAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private FeedbackCategory category;

    @Column(nullable = false, length = 20)
    private String dateRange;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    @Column(nullable = false)
    private Integer analyzedResponses = 0;

    @Column(nullable = false)
    private Integer positiveCount = 0;

    @Column(nullable = false)
    private Integer neutralCount = 0;

    @Column(nullable = false)
    private Integer negativeCount = 0;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String topicsJson;

    @Column(columnDefinition = "TEXT")
    private String concernsJson;

    @Column(columnDefinition = "TEXT")
    private String suggestionsJson;

    @Column(nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    public FeedbackAnalysis() {
    }

    @PrePersist
    protected void onCreate() {
        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }
    }

    public void recordAnalysis(
            Organization organization,
            FeedbackCategory category,
            String dateRange,
            LocalDate periodStart,
            LocalDate periodEnd,
            int analyzedResponses,
            int positiveCount,
            int neutralCount,
            int negativeCount,
            String summary,
            String topicsJson,
            String concernsJson,
            String suggestionsJson
    ) {
        Objects.requireNonNull(organization, "Organization is required");

        if (dateRange == null || dateRange.isBlank()) {
            throw new IllegalArgumentException("Date range is required");
        }

        if (periodStart != null && periodEnd != null && periodStart.isAfter(periodEnd)) {
            throw new IllegalArgumentException("Period start cannot be after period end");
        }

        if (analyzedResponses < 0 || positiveCount < 0 || neutralCount < 0 || negativeCount < 0) {
            throw new IllegalArgumentException("Analysis counts cannot be negative");
        }

        if (positiveCount + neutralCount + negativeCount != analyzedResponses) {
            throw new IllegalArgumentException("Sentiment counts must equal analyzed responses");
        }

        this.organization = organization;
        this.category = category;
        this.dateRange = dateRange;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.analyzedResponses = analyzedResponses;
        this.positiveCount = positiveCount;
        this.neutralCount = neutralCount;
        this.negativeCount = negativeCount;
        this.summary = summary;
        this.topicsJson = topicsJson;
        this.concernsJson = concernsJson;
        this.suggestionsJson = suggestionsJson;
    }

    public boolean hasConsistentSentiment() {
        int positive = positiveCount == null ? 0 : positiveCount;
        int neutral = neutralCount == null ? 0 : neutralCount;
        int negative = negativeCount == null ? 0 : negativeCount;
        int total = analyzedResponses == null ? 0 : analyzedResponses;
        return positive + neutral + negative == total;
    }

    public boolean needsRefresh(LocalDateTime latestSubmission) {
        if (latestSubmission == null) {
            return false;
        }
        return !hasConsistentSentiment()
                || generatedAt == null
                || latestSubmission.isAfter(generatedAt);
    }

    public Long getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public FeedbackCategory getCategory() {
        return category;
    }

    public String getDateRange() {
        return dateRange;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public Integer getAnalyzedResponses() {
        return analyzedResponses;
    }

    public Integer getPositiveCount() {
        return positiveCount;
    }

    public Integer getNeutralCount() {
        return neutralCount;
    }

    public Integer getNegativeCount() {
        return negativeCount;
    }

    public String getSummary() {
        return summary;
    }

    public String getTopicsJson() {
        return topicsJson;
    }

    public String getConcernsJson() {
        return concernsJson;
    }

    public String getSuggestionsJson() {
        return suggestionsJson;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
}
