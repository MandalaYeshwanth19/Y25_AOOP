
package com.example.backend.controller.settings;

import com.example.backend.dto.settings.AdminProfileResponse;
import com.example.backend.dto.settings.AdminProfileUpdateRequest;
import com.example.backend.dto.settings.ChangePasswordRequest;
import com.example.backend.dto.settings.NotificationPreferencesRequest;
import com.example.backend.service.settings.AdminSettingsService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/settings")
public class AdminSettingsController {

    private final AdminSettingsService adminSettingsService;

    public AdminSettingsController(
            AdminSettingsService adminSettingsService
    ) {
        this.adminSettingsService = adminSettingsService;
    }

    @GetMapping
    public ResponseEntity<AdminProfileResponse> getSettings(
            @RequestParam Long userId
    ) {
        AdminProfileResponse response =
                adminSettingsService.getSettings(userId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<AdminProfileResponse> updateProfile(
            @RequestParam Long userId,
            @Valid @RequestBody AdminProfileUpdateRequest request
    ) {
        AdminProfileResponse response =
                adminSettingsService.updateProfile(userId, request);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/preferences")
    public ResponseEntity<AdminProfileResponse> updatePreferences(
            @RequestParam Long userId,
            @RequestBody NotificationPreferencesRequest request
    ) {
        AdminProfileResponse response =
                adminSettingsService.updatePreferences(userId, request);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/password")
    public ResponseEntity<String> changePassword(
            @RequestParam Long userId,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        adminSettingsService.changePassword(userId, request);

        return ResponseEntity.ok("Password changed successfully");
    }
}
