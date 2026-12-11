package com.torin.writer.kafka.batch.buffer;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.kafka.support.Acknowledgment;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.model.ProcessResult;

public class BatchBuffer<T> {

    private final int batchSize;
    private final BatchProcessor<T> processor;
    private Acknowledgment ack = null;

    private final List<T> buffer = new ArrayList<>();
    private final Object lock = new Object();

    public BatchBuffer(int batchSize, BatchProcessor<T> processor) {
        this.batchSize = batchSize;
        this.processor = processor;
    }

    public Class<T> getType() {
        return processor.getType();
    }

    public Optional<ProcessResult> add(List<T> items) throws SQLException {
        List<T> batchToFlush = null;
        synchronized (lock) {
            buffer.addAll(items);
            if (buffer.size() >= batchSize) {
                batchToFlush = new ArrayList<>(buffer);
                buffer.clear();
            }
        }

        if (batchToFlush == null) {
            return Optional.empty();
        }

        ProcessResult result = processor.process(batchToFlush);
        if (this.ack != null) {
            this.ack.acknowledge();
            this.ack = null;
        }
        return Optional.of(result);
    }

    public void setAcknowledgment(Acknowledgment ack) {
        this.ack = ack;
    }

    public void clear() {
        synchronized (lock) {
            buffer.clear();
        }
    }
}
