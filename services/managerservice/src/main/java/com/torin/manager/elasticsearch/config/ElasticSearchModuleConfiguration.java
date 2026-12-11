package com.torin.manager.elasticsearch.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.torin.manager.elasticsearch.adapter.LogHandlerAdapter;
import com.torin.manager.elasticsearch.adapter.NoOpLogHandlerAdapter;
import com.torin.manager.elasticsearch.port.LogHandlerPort;
import com.torin.manager.elasticsearch.repository.LogHandlerRepository;

@Configuration
public class ElasticSearchModuleConfiguration {
    @Bean
    @ConditionalOnProperty(name = "es.enabled", havingValue = "true", matchIfMissing = true)
    public LogHandlerPort elasticAdapter(LogHandlerRepository repository) {
        return new LogHandlerAdapter(repository);
    }

    @Bean
    @ConditionalOnMissingBean(LogHandlerPort.class)
    public LogHandlerPort noopAdapter() {
        return new NoOpLogHandlerAdapter();
    }
}
