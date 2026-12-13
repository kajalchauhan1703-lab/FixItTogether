package com.fixittogether.controller;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// A small test API that proves the server and database are working.
@RestController                // this class answers web requests with data
@RequestMapping("/api")        // every address in this class starts with /api
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    // Spring creates the JdbcTemplate and passes it in for us
    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/health")     // runs for GET /api/health
    public Map<String, String> health() {
        // Ask MySQL which database we are connected to
        String database = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);

        // Spring turns this Map into JSON
        return Map.of("status", "UP", "database", database);
    }
}
