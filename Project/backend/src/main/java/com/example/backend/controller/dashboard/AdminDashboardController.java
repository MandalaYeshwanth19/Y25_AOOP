
package com.example.backend.controller.dashboard;

import com.example.backend.dto.dashboard.AdminDashboardResponse;
import com.example.backend.service.dashboard.AdminDashboardService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(
            AdminDashboardService adminDashboardService
    ) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping
    public ResponseEntity<AdminDashboardResponse> getDashboard(
            @RequestParam Long userId
    ) {

        AdminDashboardResponse response =
                adminDashboardService.getDashboard(userId);

        return ResponseEntity.ok(response);
    }
}
