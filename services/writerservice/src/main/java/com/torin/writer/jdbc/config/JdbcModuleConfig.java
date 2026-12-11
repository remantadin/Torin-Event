package com.torin.writer.jdbc.config;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.torin.writer.jdbc.adapter.BatchRepositoryAdapter;
import com.torin.writer.jdbc.adapter.JdbcQueryAdapter;
import com.torin.writer.jdbc.adapter.NoOpBatchRepositoryAdapter;
import com.torin.writer.jdbc.adapter.NoOpJdbcQueryAdapter;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.jdbc.port.JdbcQueryPort;
import com.torin.writer.jdbc.service.UserBatchService;
import com.torin.writer.jdbc.service.WordGroupAllBatchService;

@Configuration
public class JdbcModuleConfig {
    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    JdbcQueryPort jdbcQueryAdapter(DataSource dataSource) {
        return new JdbcQueryAdapter(dataSource);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    JdbcQueryPort noopJdbcQueryAdapter() {
        return new NoOpJdbcQueryAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    BatchRepositoryPort batchRepositoryAdapter(DataSource dataSource, WordGroupAllBatchService wordGroupAllBatchService,
            UserBatchService userBatchService) {
        return new BatchRepositoryAdapter(dataSource, wordGroupAllBatchService, userBatchService);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    BatchRepositoryPort noopBatchRepositoryAdapter() {
        return new NoOpBatchRepositoryAdapter();
    }
}
