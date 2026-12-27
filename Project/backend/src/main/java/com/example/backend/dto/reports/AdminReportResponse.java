
package com.example.backend.dto.reports;

import java.util.List;

public class AdminReportResponse {

    private ReportSummaryResponse summary;
    private List<RatingTrendResponse> ratingTrend;
    private SentimentDistribution sentiment;
    private List<CategoryComparisonResponse> categories;

    public AdminReportResponse() {
    }

    public AdminReportResponse(
            ReportSummaryResponse summary,
            List<RatingTrendResponse> ratingTrend,
            SentimentDistribution sentiment,
            List<CategoryComparisonResponse> categories
    ) {
        this.summary = summary;
        this.ratingTrend = ratingTrend;
        this.sentiment = sentiment;
        this.categories = categories;
    }

    public ReportSummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(ReportSummaryResponse summary) {
        this.summary = summary;
    }

    public List<RatingTrendResponse> getRatingTrend() {
        return ratingTrend;
    }

    public void setRatingTrend(List<RatingTrendResponse> ratingTrend) {
        this.ratingTrend = ratingTrend;
    }

    public SentimentDistribution getSentiment() {
        return sentiment;
    }

    public void setSentiment(SentimentDistribution sentiment) {
        this.sentiment = sentiment;
    }

    public List<CategoryComparisonResponse> getCategories() {
        return categories;
    }

    public void setCategories(List<CategoryComparisonResponse> categories) {
        this.categories = categories;
    }

    public static class SentimentDistribution {

        private Long positive;
        private Long neutral;
        private Long negative;

        public SentimentDistribution() {
        }

        public SentimentDistribution(
                Long positive,
                Long neutral,
                Long negative
        ) {
            this.positive = positive;
            this.neutral = neutral;
            this.negative = negative;
        }

        public Long getPositive() {
            return positive;
        }

        public void setPositive(Long positive) {
            this.positive = positive;
        }

        public Long getNeutral() {
            return neutral;
        }

        public void setNeutral(Long neutral) {
            this.neutral = neutral;
        }

        public Long getNegative() {
            return negative;
        }

        public void setNegative(Long negative) {
            this.negative = negative;
        }
    }
}
