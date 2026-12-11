package com.torin.writer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "instance")
public class InstanceProperties {
    private String id;
}
