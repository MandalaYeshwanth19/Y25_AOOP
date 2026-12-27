package com.example.backend.controller.respondent;

import com.example.backend.dto.respondent.RespondentDashboardResponse;
import com.example.backend.service.respondent.RespondentDashboardService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/respondent")
public class RespondentDashboardController {

    private final RespondentDashboardService respondentDashboardService;

    public RespondentDashboardController(
            RespondentDashboardService respondentDashboardService
    ) {
        this.respondentDashboardService = respondentDashboardService;
    }

    @GetMapping("/dashboard")
    public RespondentDashboardResponse getDashboard(
            @RequestParam Long userId
    ) {
        return respondentDashboardService.getDashboard(userId);
    }
}
