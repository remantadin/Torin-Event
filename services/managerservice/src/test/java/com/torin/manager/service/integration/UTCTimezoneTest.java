package com.torin.manager.service.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.persistence.EntityManager;

@SpringBootTest
public class UTCTimezoneTest extends AbstractPostgresIT {
    @Autowired
    EntityManager entityManager;

    @Test
    void shouldUTCTimezone() {
        assertThat(entityManager.createNativeQuery("SHOW TIMEZONE", String.class).getSingleResult())
                .isEqualTo("UTC");

    }
}
