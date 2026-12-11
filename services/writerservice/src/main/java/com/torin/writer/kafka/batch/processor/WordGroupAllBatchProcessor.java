package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultWordGroupAll;
import com.torin.writer.dto.WordGroupAllDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class WordGroupAllBatchProcessor implements BatchProcessor<WordGroupAllDto> {
    private final BatchRepositoryPort batchRepository;

    public WordGroupAllBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }
    
    @Override
    public Class<WordGroupAllDto> getType() {
        return WordGroupAllDto.class;
    }

    @Override
    public ProcessResult process(List<WordGroupAllDto> batch) throws SQLException {
        BatchResultWordGroupAll batchResultWordGroupAll = batchRepository.wordGroupAllBatchWrite(batch);
        String mes = String
                .format("""
                        WordGroupAll поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s],
                        из них WordGroupAllChanged [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s],
                        из них Participants [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultWordGroupAll.resultW().getRowsUpdateOrInsert(),
                        batchResultWordGroupAll.resultW().getRowsNotAffected(),
                        batchResultWordGroupAll.resultW().getRowsUnknow(),
                        batchResultWordGroupAll.resultW().getRowsFailed(),
                        batchResultWordGroupAll.resultWC().getRowsUpdateOrInsert(),
                        batchResultWordGroupAll.resultWC().getRowsNotAffected(),
                        batchResultWordGroupAll.resultWC().getRowsUnknow(),
                        batchResultWordGroupAll.resultWC().getRowsFailed(),
                        batchResultWordGroupAll.resultP().getRowsUpdateOrInsert(),
                        batchResultWordGroupAll.resultP().getRowsNotAffected(),
                        batchResultWordGroupAll.resultP().getRowsUnknow(),
                        batchResultWordGroupAll.resultP().getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
