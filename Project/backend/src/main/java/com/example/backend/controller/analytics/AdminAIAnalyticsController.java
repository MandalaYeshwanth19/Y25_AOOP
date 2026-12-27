package com.example.backend.controller.analytics;

import com.example.backend.dto.analytics.AIAnalyticsResponse;
import com.example.backend.dto.analytics.AnalyticsFreshnessResponse;
import com.example.backend.dto.analytics.GenerateAnalysisRequest;
import com.example.backend.service.analytics.AdminAIAnalyticsService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/ai-analytics")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminAIAnalyticsController {

    private final AdminAIAnalyticsService adminAIAnalyticsService;

    public AdminAIAnalyticsController(
            AdminAIAnalyticsService adminAIAnalyticsService
    ) {
        this.adminAIAnalyticsService = adminAIAnalyticsService;
    }

    @GetMapping
    public ResponseEntity<AIAnalyticsResponse> getAnalytics(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "30d") String dateRange,
            @RequestParam(defaultValue = "all") String categoryId
    ) {
        return ResponseEntity.ok(
                adminAIAnalyticsService.getAnalytics(
                        userId,
                        dateRange,
                        categoryId
                )
        );
    }

    @GetMapping("/status")
    public ResponseEntity<AnalyticsFreshnessResponse> getAnalyticsStatus(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "30d") String dateRange,
            @RequestParam(defaultValue = "all") String categoryId
    ) {
        return ResponseEntity.ok(
                adminAIAnalyticsService.getAnalyticsStatus(
                        userId,
                        dateRange,
                        categoryId
                )
        );
    }

    @PostMapping("/generate")
    public ResponseEntity<AIAnalyticsResponse> generateAnalysis(
            @RequestParam Long userId,
            @Valid @RequestBody GenerateAnalysisRequest request
    ) {
        return ResponseEntity.ok(
                adminAIAnalyticsService.generateAnalysis(
                        userId,
                        request
                )
        );
    }
}