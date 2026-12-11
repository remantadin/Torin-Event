package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.dto.GiftsDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class GiftsBatchProcessor implements BatchProcessor<GiftsDto> {
    private final BatchRepositoryPort batchRepository;

    public GiftsBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }

    @Override
    public Class<GiftsDto> getType() {
        return GiftsDto.class;
    }

    @Override
    public ProcessResult process(List<GiftsDto> batch) throws SQLException {
        BatchResultDto batchResultDto = batchRepository.giftsBatchWrite(batch);
        String mes = String
                .format("""
                        Gifts поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultDto.getRowsUpdateOrInsert(),
                        batchResultDto.getRowsNotAffected(),
                        batchResultDto.getRowsUnknow(),
                        batchResultDto.getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
