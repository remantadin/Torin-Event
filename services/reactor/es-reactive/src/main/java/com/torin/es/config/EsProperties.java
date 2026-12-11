package com.torin.es.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ConfigurationProperties(prefix = "elasticsearch")
public class EsProperties {

    private List<String> uris = new ArrayList<>();

    private String cert;

    private String username;

    private String password;

    private boolean https;

    private String certificatePath;
}
