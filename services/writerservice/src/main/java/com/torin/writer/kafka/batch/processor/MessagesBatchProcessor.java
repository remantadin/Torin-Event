package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.dto.MessageDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class MessagesBatchProcessor implements BatchProcessor<MessageDto> {
    private final BatchRepositoryPort batchRepository;

    public MessagesBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }

    @Override
    public Class<MessageDto> getType() {
        return MessageDto.class;
    }

    @Override
    public ProcessResult process(List<MessageDto> batch) throws SQLException {
        BatchResultDto batchResultDto = batchRepository.messagesBatchWrite(batch);
        String mes = String
                .format("""
                        Messages поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultDto.getRowsUpdateOrInsert(),
                        batchResultDto.getRowsNotAffected(),
                        batchResultDto.getRowsUnknow(),
                        batchResultDto.getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
