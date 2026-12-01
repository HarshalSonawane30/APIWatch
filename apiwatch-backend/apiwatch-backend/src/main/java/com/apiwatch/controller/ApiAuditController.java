package com.apiwatch.controller;

import com.apiwatch.dto.ApiAuditResponse;
import com.apiwatch.service.ApiAuditService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class ApiAuditController {

    private final ApiAuditService auditService;

    public ApiAuditController(ApiAuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/{apiId}")
    public ResponseEntity<List<ApiAuditResponse>> getAuditHistory(
            @PathVariable Long apiId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(auditService.getApiAuditHistory(
                apiId,
                userDetails.getUsername()
        ));
    }

    @GetMapping("/{apiId}/paginated")
    public ResponseEntity<Page<ApiAuditResponse>> getPaginatedAuditHistory(
            @PathVariable Long apiId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(auditService.getPaginatedAuditHistory(
                apiId,
                userDetails.getUsername(),
                page,
                size
        ));
    }
}
