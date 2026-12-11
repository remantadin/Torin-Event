package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.dto.ChatDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class ChatBatchProcessor implements BatchProcessor<ChatDto> {
    private final BatchRepositoryPort batchRepository;

    public ChatBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }

    @Override
    public Class<ChatDto> getType() {
        return ChatDto.class;
    }

    @Override
    public ProcessResult process(List<ChatDto> batch) throws SQLException {
        BatchResultDto batchResultDto = batchRepository.chatBatchWrite(batch);
        String mes = String
                .format("""
                        Chat поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultDto.getRowsUpdateOrInsert(),
                        batchResultDto.getRowsNotAffected(),
                        batchResultDto.getRowsUnknow(),
                        batchResultDto.getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
