
package com.example.backend.controller.organization;

import com.example.backend.dto.organization.AdminOrganizationRequest;
import com.example.backend.dto.organization.AdminOrganizationResponse;
import com.example.backend.service.organization.AdminOrganizationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/organization")
public class AdminOrganizationController {

    private final AdminOrganizationService adminOrganizationService;

    public AdminOrganizationController(
            AdminOrganizationService adminOrganizationService
    ) {
        this.adminOrganizationService = adminOrganizationService;
    }

    @GetMapping
    public ResponseEntity<AdminOrganizationResponse> getOrganization(
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
                adminOrganizationService.getOrganization(userId)
        );
    }

    @PutMapping
    public ResponseEntity<AdminOrganizationResponse> updateOrganization(
            @RequestParam Long userId,
            @Valid @RequestBody AdminOrganizationRequest request
    ) {
        return ResponseEntity.ok(
                adminOrganizationService.updateOrganization(userId, request)
        );
    }
}
