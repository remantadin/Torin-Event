package com.torin.manager.service.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@ActiveProfiles("test2")
@Import({
        PostgresTestConfiguration.class
})
public abstract class AbstractKafkaPostgresIT {

}
