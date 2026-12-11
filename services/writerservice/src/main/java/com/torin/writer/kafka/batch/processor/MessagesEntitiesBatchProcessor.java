package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.dto.MessagesEntitiesDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class MessagesEntitiesBatchProcessor implements BatchProcessor<MessagesEntitiesDto> {
    private final BatchRepositoryPort batchRepository;

    public MessagesEntitiesBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }
    
    @Override
    public Class<MessagesEntitiesDto> getType() {
        return MessagesEntitiesDto.class;
    }

    @Override
    public ProcessResult process(List<MessagesEntitiesDto> batch) throws SQLException {
        BatchResultDto batchResultDto = batchRepository.messagesEntitiesBatchWrite(batch);
        String mes = String
                .format("""
                        MessagesEntities поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultDto.getRowsUpdateOrInsert(),
                        batchResultDto.getRowsNotAffected(),
                        batchResultDto.getRowsUnknow(),
                        batchResultDto.getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
