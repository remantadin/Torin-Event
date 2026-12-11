package com.torin.writer.kafka.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "kafka-to-db")
public class KafkaToDbProperties {

    private String topicForLogs;
    private String topicForStatus;
    private String topicForEvents;
    private String keyForLogs;

    private Kafka kafka;

    private Topics topics;

    @Data 
    public static class Kafka {
        private String bootstrapServers;
        private Map<String, Object> consumer = new HashMap<>();
        private Map<String, Object> listener = new HashMap<>();
    }
    
    @Data
    public static class Topics {
        private Topic user;
        private Topic chat;
        private Topic adminChats;
        private Topic reactions;
        private Topic reactionsGeneral;
        private Topic gifts;
        private Topic messages;
        private Topic messagesEntities;
        private Topic messagesProperties;
        private Topic taskChats;
        private Topic wordGroupAll;
    }
    
    @Data 
    public static class Topic {
        private String name;
        private String groupId;
        private Integer size;
    }
}
