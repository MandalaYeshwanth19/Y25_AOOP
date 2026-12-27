
package com.example.backend.dto.reports;
import com.example.backend.dto.analytics.SentimentMetricResponse;

public class SentimentDistributionResponse {

    private SentimentMetricResponse positive;
    private SentimentMetricResponse neutral;
    private SentimentMetricResponse negative;

    public SentimentDistributionResponse() {
    }

    public SentimentDistributionResponse(
            SentimentMetricResponse positive,
            SentimentMetricResponse neutral,
            SentimentMetricResponse negative
    ) {
        this.positive = positive;
        this.neutral = neutral;
        this.negative = negative;
    }

    public SentimentMetricResponse getPositive() {
        return positive;
    }

    public void setPositive(SentimentMetricResponse positive) {
        this.positive = positive;
    }

    public SentimentMetricResponse getNeutral() {
        return neutral;
    }

    public void setNeutral(SentimentMetricResponse neutral) {
        this.neutral = neutral;
    }

    public SentimentMetricResponse getNegative() {
        return negative;
    }

    public void setNegative(SentimentMetricResponse negative) {
        this.negative = negative;
    }
}
