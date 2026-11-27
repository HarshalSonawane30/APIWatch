package com.apiwatch.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class DatabaseController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping({"/api/database/test", "/api/database/connection"})
    public Map<String, Object> testDatabase() {

        Map<String, Object> result =
                jdbcTemplate.queryForMap(
                        "SELECT SYSDATE AS CURRENT_DATE FROM DUAL"
                );

        return Map.of(
                "database", "Oracle",
                "status", "CONNECTED",
                "result", result.get("CURRENT_DATE").toString()
        );
    }
}
