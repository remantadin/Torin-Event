package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.dto.ReactionsGeneralDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class ReactionsGeneralBatchProcessor implements BatchProcessor<ReactionsGeneralDto> {
    private final BatchRepositoryPort batchRepository;

    public ReactionsGeneralBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }
    
    @Override
    public Class<ReactionsGeneralDto> getType() {
        return ReactionsGeneralDto.class;
    }

    @Override
    public ProcessResult process(List<ReactionsGeneralDto> batch) throws SQLException {
        BatchResultDto batchResultDto = batchRepository.reactionsGeneralBatchWrite(batch);
        String mes = String
                .format("""
                        ReactionsGeneral поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultDto.getRowsUpdateOrInsert(),
                        batchResultDto.getRowsNotAffected(),
                        batchResultDto.getRowsUnknow(),
                        batchResultDto.getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
