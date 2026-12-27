
package com.example.backend.controller.feedback.category;

import com.example.backend.dto.feedback.category.CategoryRequest;
import com.example.backend.dto.feedback.category.CategoryResponse;
import com.example.backend.service.feedback.category.AdminCategoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final AdminCategoryService adminCategoryService;

    public AdminCategoryController(
            AdminCategoryService adminCategoryService
    ) {
        this.adminCategoryService = adminCategoryService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getCategories(
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
                adminCategoryService.getCategories(userId)
        );
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @RequestParam Long userId,
            @Valid @RequestBody CategoryRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminCategoryService.createCategory(userId, request));
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @RequestParam Long userId,
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryRequest request
    ) {
        return ResponseEntity.ok(
                adminCategoryService.updateCategory(
                        userId,
                        categoryId,
                        request
                )
        );
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deactivateCategory(
            @RequestParam Long userId,
            @PathVariable Long categoryId
    ) {
        adminCategoryService.deactivateCategory(userId, categoryId);
        return ResponseEntity.noContent().build();
    }
}
