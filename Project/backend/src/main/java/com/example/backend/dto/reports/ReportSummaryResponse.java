
package com.example.backend.dto.reports;

public class ReportSummaryResponse {

    private Long totalResponses;
    private Double averageRating;
    private Integer positivePercentage;

    public ReportSummaryResponse() {
    }

    public ReportSummaryResponse(
            Long totalResponses,
            Double averageRating,
            Integer positivePercentage
    ) {
        this.totalResponses = totalResponses;
        this.averageRating = averageRating;
        this.positivePercentage = positivePercentage;
    }

    public Long getTotalResponses() {
        return totalResponses;
    }

    public void setTotalResponses(Long totalResponses) {
        this.totalResponses = totalResponses;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getPositivePercentage() {
        return positivePercentage;
    }

    public void setPositivePercentage(Integer positivePercentage) {
        this.positivePercentage = positivePercentage;
    }
}
