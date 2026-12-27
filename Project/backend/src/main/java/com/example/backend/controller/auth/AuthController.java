
package com.example.backend.controller.auth;

import com.example.backend.dto.auth.AdminRegistrationRequest;
import com.example.backend.dto.auth.AdminRegistrationResponse;
import com.example.backend.dto.organization.JoinOrganizationRequest;
import com.example.backend.dto.organization.JoinOrganizationResponse;
import com.example.backend.dto.auth.LoginRequest;
import com.example.backend.dto.auth.LoginResponse;
import com.example.backend.service.auth.AdminRegistrationService;
import com.example.backend.service.organization.OrganizationJoinService;
import com.example.backend.service.auth.LoginService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AdminRegistrationService adminRegistrationService;
    private final OrganizationJoinService organizationJoinService;
    private final LoginService loginService;

    public AuthController(
            AdminRegistrationService adminRegistrationService,
            OrganizationJoinService organizationJoinService,
            LoginService loginService) {

        this.adminRegistrationService = adminRegistrationService;
        this.organizationJoinService = organizationJoinService;
        this.loginService = loginService;
    }

    @PostMapping("/register/admin")
    public ResponseEntity<AdminRegistrationResponse> registerAdmin(
            @Valid @RequestBody AdminRegistrationRequest request) {

        AdminRegistrationResponse response =
                adminRegistrationService.registerAdmin(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/join-organization")
    public ResponseEntity<JoinOrganizationResponse> joinOrganization(
            @Valid @RequestBody JoinOrganizationRequest request) {

        JoinOrganizationResponse response =
                organizationJoinService.joinOrganization(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = loginService.login(request);

        return ResponseEntity.ok(response);
    }
}
