
package com.example.backend.controller.user;

import com.example.backend.dto.user.AdminUserRequest;
import com.example.backend.dto.user.AdminUserResponse;
import com.example.backend.service.user.AdminUserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> getUsers(
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
                adminUserService.getUsers(userId)
        );
    }

    @PostMapping
    public ResponseEntity<AdminUserResponse> addUser(
            @RequestParam Long userId,
            @Valid @RequestBody AdminUserRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                adminUserService.addUser(userId, request)
        );
    }

    @PutMapping("/{targetUserId}")
    public ResponseEntity<AdminUserResponse> updateUser(
            @RequestParam Long userId,
            @PathVariable Long targetUserId,
            @Valid @RequestBody AdminUserRequest request
    ) {
        return ResponseEntity.ok(
                adminUserService.updateUser(userId, targetUserId, request)
        );
    }

    @DeleteMapping("/{targetUserId}")
    public ResponseEntity<Void> deleteUser(
            @RequestParam Long userId,
            @PathVariable Long targetUserId
    ) {
        adminUserService.deleteUser(userId, targetUserId);
        return ResponseEntity.noContent().build();
    }
}
