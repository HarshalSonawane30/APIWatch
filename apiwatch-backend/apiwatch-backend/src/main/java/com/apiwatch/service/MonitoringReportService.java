package com.apiwatch.service;

import com.apiwatch.entity.ApiCheckResult;
import com.apiwatch.repository.ApiCheckResultRepository;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class MonitoringReportService {

    private static final int MAX_EXPORT_ROWS = 10_000;

    private final ApiCheckResultRepository resultRepository;

    public MonitoringReportService(ApiCheckResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    @Transactional(readOnly = true)
    public String generateCsv(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        LocalDateTime end = LocalDateTime.now();
        List<ApiCheckResult> results = resultRepository
                .findTop10001ByMonitoredApi_User_EmailAndCheckedAtBetweenOrderByCheckedAtAsc(
                        normalizedEmail,
                        end.minusDays(30),
                        end
                );

        if (results.size() > MAX_EXPORT_ROWS) {
            throw new ResponseStatusException(
                    HttpStatusCode.valueOf(413),
                    "Monitoring report exceeds the 10000 row export limit"
            );
        }

        StringBuilder csv = new StringBuilder(
                "Result ID,API ID,HTTP Status,Response Time,Success,"
                        + "Error Message,Checked At\r\n"
        );
        for (ApiCheckResult result : results) {
            appendRow(csv,
                    result.getResultId(),
                    result.getMonitoredApi().getApiId(),
                    result.getHttpStatus(),
                    result.getResponseTimeMs(),
                    result.getIsSuccess(),
                    result.getErrorMessage(),
                    result.getCheckedAt()
            );
        }
        return csv.toString();
    }

    private void appendRow(StringBuilder csv, Object... values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                csv.append(',');
            }
            csv.append(escapeCsv(values[i] == null ? null : values[i].toString()));
        }
        csv.append("\r\n");
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }

        String safeValue = value;
        int firstMeaningfulCharacter = 0;
        while (firstMeaningfulCharacter < safeValue.length()
                && (Character.isWhitespace(safeValue.charAt(firstMeaningfulCharacter))
                || Character.isISOControl(safeValue.charAt(firstMeaningfulCharacter)))) {
            firstMeaningfulCharacter++;
        }
        if (firstMeaningfulCharacter < safeValue.length()) {
            char first = safeValue.charAt(firstMeaningfulCharacter);
            if (first == '=' || first == '+' || first == '-' || first == '@') {
                safeValue = "'" + safeValue;
            }
        }

        return "\"" + safeValue.replace("\"", "\"\"") + "\"";
    }
}
