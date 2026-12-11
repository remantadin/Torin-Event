package com.torin.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient managerWebClient(
            @Value("${api.manager.url}") String managerUrl) {

        return WebClient.builder()
                .baseUrl(managerUrl)
                .build();
    }
}
