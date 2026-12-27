
package com.example.backend.dto.reports;

public class RatingTrendResponse {

    private String label;
    private Long count;
    private Double average;

    public RatingTrendResponse() {
    }

    public RatingTrendResponse(
            String label,
            Long count,
            Double average
    ) {
        this.label = label;
        this.count = count;
        this.average = average;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    public Double getAverage() {
        return average;
    }

    public void setAverage(Double average) {
        this.average = average;
    }
}