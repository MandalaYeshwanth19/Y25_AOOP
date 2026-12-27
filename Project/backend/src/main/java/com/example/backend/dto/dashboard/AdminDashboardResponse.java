
package com.example.backend.dto.dashboard;
import com.example.backend.dto.reports.SentimentDistributionResponse;

import java.util.List;

public class AdminDashboardResponse {

    private DashboardMetricsResponse metrics;
    private List<FeedbackActivityResponse> activity;
    private SentimentDistributionResponse sentiment;
    private List<RecentFeedbackResponse> recentSubmissions;

    public AdminDashboardResponse() {
    }

    public AdminDashboardResponse(
            DashboardMetricsResponse metrics,
            List<FeedbackActivityResponse> activity,
            SentimentDistributionResponse sentiment,
            List<RecentFeedbackResponse> recentSubmissions
    ) {
        this.metrics = metrics;
        this.activity = activity;
        this.sentiment = sentiment;
        this.recentSubmissions = recentSubmissions;
    }

    public DashboardMetricsResponse getMetrics() {
        return metrics;
    }

    public void setMetrics(DashboardMetricsResponse metrics) {
        this.metrics = metrics;
    }

    public List<FeedbackActivityResponse> getActivity() {
        return activity;
    }

    public void setActivity(List<FeedbackActivityResponse> activity) {
        this.activity = activity;
    }

    public SentimentDistributionResponse getSentiment() {
        return sentiment;
    }

    public void setSentiment(SentimentDistributionResponse sentiment) {
        this.sentiment = sentiment;
    }

    public List<RecentFeedbackResponse> getRecentSubmissions() {
        return recentSubmissions;
    }

    public void setRecentSubmissions(
            List<RecentFeedbackResponse> recentSubmissions
    ) {
        this.recentSubmissions = recentSubmissions;
    }
}
