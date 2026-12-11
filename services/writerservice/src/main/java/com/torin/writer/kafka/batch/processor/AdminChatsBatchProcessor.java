package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.AdminChatDto;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class AdminChatsBatchProcessor implements BatchProcessor<AdminChatDto> {
    private final BatchRepositoryPort batchRepository;

    public AdminChatsBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }

    @Override
    public Class<AdminChatDto> getType() {
        return AdminChatDto.class;
    }

    @Override
    public ProcessResult process(List<AdminChatDto> batch) throws SQLException {
        BatchResultDto batchResultDto = batchRepository.adminChatsBatchWrite(batch);
        String mes = String
                .format("""
                        AdminChats поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultDto.getRowsUpdateOrInsert(),
                        batchResultDto.getRowsNotAffected(),
                        batchResultDto.getRowsUnknow(),
                        batchResultDto.getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
