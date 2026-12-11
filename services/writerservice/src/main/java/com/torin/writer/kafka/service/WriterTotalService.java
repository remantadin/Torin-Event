package com.torin.writer.kafka.service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.torin.writer.event.MetricEvent;
import com.torin.writer.model.StatisticByTopic;

@Service
public class WriterTotalService {
    private AtomicLong totalMessages = new AtomicLong();
    private AtomicLong totalErrors = new AtomicLong();
    private Map<Class<?>, StatisticByTopic> totalByTopic = new ConcurrentHashMap<>();

    public <T> void updateStatistics(Class<T> clazz, int val, Instant lastUpdate) {
        totalMessages.addAndGet(val);
        StatisticByTopic stata = totalByTopic.computeIfAbsent(clazz, k -> new StatisticByTopic());
        stata.addMessages(val);
        stata.setLastUpdate(lastUpdate);
    }

    public <T> void incrementError(Class<T> clazz) {
        totalErrors.incrementAndGet();
        StatisticByTopic stata = totalByTopic.computeIfAbsent(clazz, k -> new StatisticByTopic());
        stata.incrementErrors();
    }

    public <T> Optional<StatisticByTopic> getTotalByTopic(Class<T> clazz) {
        return Optional.ofNullable(totalByTopic.get(clazz));
    }

    public void clean() {
        totalMessages.addAndGet(0);
        totalErrors.addAndGet(0);
        totalByTopic.clear();
    }

    public Instant getMinLastUpdateAt() {
        return totalByTopic.values().stream().map(StatisticByTopic::getLastUpdate).min(Instant::compareTo)
                .orElse(Instant.EPOCH);
    }

    public MetricEvent create(String writerId) {
        return new MetricEvent(writerId, this.totalMessages.get(), this.totalErrors.get(), getMinLastUpdateAt());
    }
}
