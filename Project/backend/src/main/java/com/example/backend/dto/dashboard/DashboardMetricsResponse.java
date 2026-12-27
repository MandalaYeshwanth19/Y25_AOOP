
package com.example.backend.dto.dashboard;

public class DashboardMetricsResponse {

    private Long totalFeedback;
    private Long activeForms;
    private Double averageRating;
    private Long totalUsers;
    private Long activeUsers;

    public DashboardMetricsResponse() {
    }

    public DashboardMetricsResponse(
            Long totalFeedback,
            Long activeForms,
            Double averageRating,
            Long totalUsers,
            Long activeUsers
    ) {
        this.totalFeedback = totalFeedback;
        this.activeForms = activeForms;
        this.averageRating = averageRating;
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
    }

    public Long getTotalFeedback() {
        return totalFeedback;
    }

    public void setTotalFeedback(Long totalFeedback) {
        this.totalFeedback = totalFeedback;
    }

    public Long getActiveForms() {
        return activeForms;
    }

    public void setActiveForms(Long activeForms) {
        this.activeForms = activeForms;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public Long getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(Long activeUsers) {
        this.activeUsers = activeUsers;
    }
}
