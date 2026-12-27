
package com.example.backend.controller.feedback.submission;

import com.example.backend.dto.feedback.submission.AdminResponseDetails;
import com.example.backend.dto.feedback.submission.AdminResponseSummary;
import com.example.backend.service.feedback.submission.AdminResponseService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/responses")
public class AdminResponseController {

    private final AdminResponseService adminResponseService;

    public AdminResponseController(
            AdminResponseService adminResponseService
    ) {
        this.adminResponseService = adminResponseService;
    }

    @GetMapping
    public ResponseEntity<List<AdminResponseSummary>> getResponses(
            @RequestParam Long userId,
            @RequestParam(required = false) Long formId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "30d") String dateRange,
            @RequestParam(required = false) String search
    ) {

        List<AdminResponseSummary> responses =
                adminResponseService.getResponses(
                        userId,
                        formId,
                        categoryId,
                        dateRange,
                        search
                );

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{submissionId}")
    public ResponseEntity<AdminResponseDetails> getResponseDetails(
            @RequestParam Long userId,
            @PathVariable Long submissionId
    ) {

        AdminResponseDetails response =
                adminResponseService.getResponseDetails(
                        userId,
                        submissionId
                );

        return ResponseEntity.ok(response);
    }
}
