package com.torin.writer.model;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import lombok.NoArgsConstructor;

@NoArgsConstructor 
public class StatisticByTopic {
    private AtomicLong totalMessages = new AtomicLong();
    private AtomicLong totalErrors = new AtomicLong();
    private Instant lastUpdate = Instant.EPOCH;

    public void addMessages(long val) {
        totalMessages.addAndGet(val);
    }

    public void incrementErrors() {
        totalErrors.incrementAndGet();
    }

    public void setLastUpdate(Instant last) {
        this.lastUpdate = last;
    }

    public long getMessages() {
        return totalMessages.get();
    }

    public Instant getLastUpdate() {
        return this.lastUpdate;
    }
}
