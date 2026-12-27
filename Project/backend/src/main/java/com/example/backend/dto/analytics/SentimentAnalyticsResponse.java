
package com.example.backend.dto.analytics;

public class SentimentAnalyticsResponse {

    private Integer percentage;
    private Integer count;

    public SentimentAnalyticsResponse() {
    }

    public SentimentAnalyticsResponse(Integer percentage, Integer count) {
        this.percentage = percentage;
        this.count = count;
    }

    public Integer getPercentage() {
        return percentage;
    }

    public void setPercentage(Integer percentage) {
        this.percentage = percentage;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
