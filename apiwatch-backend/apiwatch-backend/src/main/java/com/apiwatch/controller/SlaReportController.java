package com.apiwatch.controller;

import com.apiwatch.service.SlaReportExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class SlaReportController {

    private final SlaReportExportService exportService;

    public SlaReportController(SlaReportExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/sla/{apiId}/csv")
    public ResponseEntity<byte[]> downloadSlaReport(
            @PathVariable Long apiId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(defaultValue = "99.9") double targetSla,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        byte[] csv = exportService.generateCsv(
                apiId,
                userDetails.getUsername(),
                startDate,
                endDate,
                targetSla
        ).getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=apiwatch-sla-report.csv"
                )
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
