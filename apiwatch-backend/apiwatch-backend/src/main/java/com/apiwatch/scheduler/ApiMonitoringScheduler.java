package com.apiwatch.scheduler;

import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.service.ApiMonitoringService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ApiMonitoringScheduler {

    private final MonitoredApiRepository apiRepository;
    private final ApiMonitoringService monitoringService;

    private final Map<Long, Long> lastCheckTimes = new ConcurrentHashMap<>();

    public ApiMonitoringScheduler(
            MonitoredApiRepository apiRepository,
            ApiMonitoringService monitoringService
    ) {
        this.apiRepository = apiRepository;
        this.monitoringService = monitoringService;
    }

    @Scheduled(fixedDelay = 5000)
    public void monitorActiveApis() {
        List<MonitoredApi> activeApis = apiRepository.findAllByIsActive(1);
        long currentTime = System.currentTimeMillis();

        for (MonitoredApi api : activeApis) {
            Long apiId = api.getApiId();
            long intervalMillis = api.getIntervalSeconds() * 1000L;
            long lastCheck = lastCheckTimes.getOrDefault(apiId, 0L);

            if (currentTime - lastCheck >= intervalMillis) {
                // Mark before running the request to avoid duplicate scheduling.
                lastCheckTimes.put(apiId, currentTime);

                try {
                    monitoringService.checkApi(
                            apiId,
                            api.getUser().getEmail()
                    );
                } catch (Exception ex) {
                    System.err.println(
                            "Monitoring failed for " + api.getApiName()
                                    + ": " + ex.getMessage()
                    );
                }
            }
        }
    }
}
