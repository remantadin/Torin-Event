package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.dto.MessagesPropertiesDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class MessagesPropertiesBatchProcessor implements BatchProcessor<MessagesPropertiesDto> {
    private final BatchRepositoryPort batchRepository;

    public MessagesPropertiesBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }
    
    @Override
    public Class<MessagesPropertiesDto> getType() {
        return MessagesPropertiesDto.class;
    }

    @Override
    public ProcessResult process(List<MessagesPropertiesDto> batch) throws SQLException {
        BatchResultDto batchResultDto = batchRepository.messagesPropBatchWrite(batch);
        String mes = String
                .format("""
                        MessagesProperties поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultDto.getRowsUpdateOrInsert(),
                        batchResultDto.getRowsNotAffected(),
                        batchResultDto.getRowsUnknow(),
                        batchResultDto.getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
