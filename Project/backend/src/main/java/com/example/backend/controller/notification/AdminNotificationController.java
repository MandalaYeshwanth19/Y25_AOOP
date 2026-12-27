
package com.example.backend.controller.notification;

import com.example.backend.dto.notification.NotificationResponse;
import com.example.backend.service.notification.AdminNotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/notifications")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminNotificationController {

    private final AdminNotificationService adminNotificationService;

    public AdminNotificationController(
            AdminNotificationService adminNotificationService
    ) {
        this.adminNotificationService = adminNotificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
                adminNotificationService.getNotifications(userId)
        );
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable Long notificationId,
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
                adminNotificationService.markAsRead(userId, notificationId)
        );
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(
            @RequestParam Long userId
    ) {
        adminNotificationService.markAllAsRead(userId);
        return ResponseEntity.noContent().build();
    }
}
