
package com.example.backend.dto.reports;

public class CategoryComparisonResponse {

    private Long id;
    private String name;
    private Long count;
    private Double average;

    public CategoryComparisonResponse() {
    }

    public CategoryComparisonResponse(
            Long id,
            String name,
            Long count,
            Double average
    ) {
        this.id = id;
        this.name = name;
        this.count = count;
        this.average = average;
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
