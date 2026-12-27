
package com.example.backend.dto.analytics;

public class SentimentMetricResponse {

    private Long count;
    private Double percentage;

    public SentimentMetricResponse() {
    }

    public SentimentMetricResponse(Long count, Double percentage) {
        this.count = count;
        this.percentage = percentage;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
}
