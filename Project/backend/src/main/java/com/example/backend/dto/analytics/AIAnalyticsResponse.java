package com.example.backend.dto.analytics;

import java.time.LocalDateTime;
import java.util.List;

public class AIAnalyticsResponse {

    private Metrics metrics;
    private SentimentDistribution sentiment;
    private AnalysisSummary summary;
    private List<TopicAnalyticsResponse> topics;
    private List<ConcernAnalyticsResponse> concerns;
    private List<SuggestionAnalyticsResponse> suggestions;
    private List<CategoryOption> categories;

    public AIAnalyticsResponse() {
    }

    public AIAnalyticsResponse(
            Metrics metrics,
            SentimentDistribution sentiment,
            AnalysisSummary summary,
            List<TopicAnalyticsResponse> topics,
            List<ConcernAnalyticsResponse> concerns,
            List<SuggestionAnalyticsResponse> suggestions,
            List<CategoryOption> categories
    ) {
        this.metrics = metrics;
        this.sentiment = sentiment;
        this.summary = summary;
        this.topics = copyList(topics);
        this.concerns = copyList(concerns);
        this.suggestions = copyList(suggestions);
        this.categories = copyList(categories);
    }

    public Metrics getMetrics() {
        return metrics;
    }

    public void setMetrics(Metrics metrics) {
        this.metrics = metrics;
    }

    public SentimentDistribution getSentiment() {
        return sentiment;
    }

    public void setSentiment(SentimentDistribution sentiment) {
        this.sentiment = sentiment;
    }

    public AnalysisSummary getSummary() {
        return summary;
    }

    public void setSummary(AnalysisSummary summary) {
        this.summary = summary;
    }

    public List<TopicAnalyticsResponse> getTopics() {
        return copyList(topics);
    }

    public void setTopics(List<TopicAnalyticsResponse> topics) {
        this.topics = copyList(topics);
    }

    public List<ConcernAnalyticsResponse> getConcerns() {
        return copyList(concerns);
    }

    public void setConcerns(List<ConcernAnalyticsResponse> concerns) {
        this.concerns = copyList(concerns);
    }

    public List<SuggestionAnalyticsResponse> getSuggestions() {
        return copyList(suggestions);
    }

    public void setSuggestions(List<SuggestionAnalyticsResponse> suggestions) {
        this.suggestions = copyList(suggestions);
    }

    public List<CategoryOption> getCategories() {
        return copyList(categories);
    }

    public void setCategories(List<CategoryOption> categories) {
        this.categories = copyList(categories);
    }

    private static <T> List<T> copyList(List<T> source) {
        return source == null ? null : List.copyOf(source);
    }

    public static class Metrics {

        private Integer analyzedResponses;

        public Metrics() {
        }

        public Metrics(Integer analyzedResponses) {
            this.analyzedResponses = analyzedResponses;
        }

        public Integer getAnalyzedResponses() {
            return analyzedResponses;
        }

        public void setAnalyzedResponses(Integer analyzedResponses) {
            this.analyzedResponses = analyzedResponses;
        }
    }

    public static class SentimentDistribution {

        private SentimentAnalyticsResponse positive;
        private SentimentAnalyticsResponse neutral;
        private SentimentAnalyticsResponse negative;

        public SentimentDistribution() {
        }

        public SentimentDistribution(
                SentimentAnalyticsResponse positive,
                SentimentAnalyticsResponse neutral,
                SentimentAnalyticsResponse negative
        ) {
            this.positive = positive;
            this.neutral = neutral;
            this.negative = negative;
        }

        public SentimentAnalyticsResponse getPositive() {
            return positive;
        }

        public void setPositive(SentimentAnalyticsResponse positive) {
            this.positive = positive;
        }

        public SentimentAnalyticsResponse getNeutral() {
            return neutral;
        }

        public void setNeutral(SentimentAnalyticsResponse neutral) {
            this.neutral = neutral;
        }

        public SentimentAnalyticsResponse getNegative() {
            return negative;
        }

        public void setNegative(SentimentAnalyticsResponse negative) {
            this.negative = negative;
        }
    }

    public static class AnalysisSummary {

        private String text;
        private LocalDateTime updatedAt;
        private Integer responseCount;

        public AnalysisSummary() {
        }

        public AnalysisSummary(
                String text,
                LocalDateTime updatedAt,
                Integer responseCount
        ) {
            this.text = text;
            this.updatedAt = updatedAt;
            this.responseCount = responseCount;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }

        public Integer getResponseCount() {
            return responseCount;
        }

        public void setResponseCount(Integer responseCount) {
            this.responseCount = responseCount;
        }
    }

    public static class CategoryOption {

        private Long id;
        private String name;

        public CategoryOption() {
        }

        public CategoryOption(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}