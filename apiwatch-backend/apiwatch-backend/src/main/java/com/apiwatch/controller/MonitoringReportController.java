package com.apiwatch.controller;

import com.apiwatch.service.MonitoringReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/reports")
public class MonitoringReportController {

    private final MonitoringReportService reportService;

    public MonitoringReportController(MonitoringReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monitoring/csv")
    public ResponseEntity<byte[]> downloadCsv(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        byte[] data = reportService.generateCsv(userDetails.getUsername())
                .getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=apiwatch-monitoring-report.csv"
                )
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }
}
