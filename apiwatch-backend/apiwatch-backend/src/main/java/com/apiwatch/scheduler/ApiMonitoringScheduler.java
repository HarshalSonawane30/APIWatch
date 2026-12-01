package com.apiwatch.scheduler;

import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.service.ApiMonitoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

@Component
@ConditionalOnProperty(
        name = "apiwatch.scheduler.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class ApiMonitoringScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiMonitoringScheduler.class);

    private final MonitoredApiRepository apiRepository;
    private final ApiMonitoringService monitoringService;
    private final Executor monitoringTaskExecutor;
    private final Map<Long, Long> lastCheckTimes = new ConcurrentHashMap<>();
    private final Set<Long> checksInFlight = ConcurrentHashMap.newKeySet();

    public ApiMonitoringScheduler(
            MonitoredApiRepository apiRepository,
            ApiMonitoringService monitoringService,
            @Qualifier("monitoringTaskExecutor") Executor monitoringTaskExecutor
    ) {
        this.apiRepository = apiRepository;
        this.monitoringService = monitoringService;
        this.monitoringTaskExecutor = monitoringTaskExecutor;
    }

    @Scheduled(fixedDelay = 5000)
    public void monitorActiveApis() {
        List<MonitoredApi> activeApis = apiRepository.findAllByIsActive(1);
        long currentTime = System.currentTimeMillis();

        for (MonitoredApi api : activeApis) {
            Long apiId = api.getApiId();
            long intervalMillis = api.getIntervalSeconds() * 1000L;
            long lastCheck = lastCheckTimes.getOrDefault(apiId, 0L);

            if (currentTime - lastCheck < intervalMillis
                    || !checksInFlight.add(apiId)) {
                continue;
            }

            lastCheckTimes.put(apiId, currentTime);
            try {
                monitoringTaskExecutor.execute(() -> {
                    try {
                        monitoringService.checkApi(
                                apiId,
                                api.getUser().getEmail()
                        );
                    } catch (Exception ex) {
                        logger.error(
                                "Monitoring failed for API {} (exception type: {})",
                                apiId,
                                ex.getClass().getSimpleName()
                        );
                    } finally {
                        checksInFlight.remove(apiId);
                    }
                });
            } catch (TaskRejectedException ex) {
                checksInFlight.remove(apiId);
                lastCheckTimes.remove(apiId, currentTime);
                logger.warn("Monitoring queue full; API {} was deferred", apiId);
            }
        }
    }
}
