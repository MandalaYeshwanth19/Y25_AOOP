
package com.example.backend.controller.reports;

import com.example.backend.dto.reports.AdminReportResponse;
import com.example.backend.service.reports.AdminReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reports")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminReportController {

    private final AdminReportService adminReportService;

    public AdminReportController(
            AdminReportService adminReportService
    ) {
        this.adminReportService = adminReportService;
    }

    @GetMapping
    public ResponseEntity<AdminReportResponse> getReport(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "6m") String dateRange,
            @RequestParam(defaultValue = "all") String categoryId,
            @RequestParam(defaultValue = "all") String formId
    ) {
        AdminReportResponse response = adminReportService.getReport(
                userId,
                dateRange,
                categoryId,
                formId
        );

        return ResponseEntity.ok(response);
    }
}
