package com.apiwatch.service;

import com.apiwatch.dto.SlaReportResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SlaReportExportServiceTest {

    @Test
    void exportsSlaReportAsCsv() {
        ApiMonitoringService monitoring = mock(ApiMonitoringService.class);
        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 30);
        when(monitoring.getSlaReport(7L, "owner@example.com", start, end, 99.9))
                .thenReturn(new SlaReportResponse(
                        7L, start, end, 10, 9, 1, 90.0, 99.9, false
                ));

        String csv = new SlaReportExportService(monitoring).generateCsv(
                7L, "owner@example.com", start, end, 99.9
        );

        assertTrue(csv.startsWith(
                "API ID,Start Date,End Date,Total Checks,Successful Checks,Failed Checks,"
                        + "Uptime Percentage,Target SLA,SLA Met\n"
        ));
        assertTrue(csv.contains("7,2026-11-01,2026-11-30,10,9,1,90.0,99.9,false"));
        verify(monitoring).getSlaReport(7L, "owner@example.com", start, end, 99.9);
    }
}
