package com.torin.writer.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class UTCTimeZoneTest extends AbstractPostgresIT {
    @Autowired 
    private JdbcTemplate jdbcTemplate;

    @Test 
    void jdbcShouldBeUTC() throws SQLException {
        String result = jdbcTemplate.queryForObject("SHOW TIMEZONE", String.class);
        assertEquals(result, "UTC");
    }
}
