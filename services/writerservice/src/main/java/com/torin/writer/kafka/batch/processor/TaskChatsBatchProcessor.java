package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.dto.TaskChatDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class TaskChatsBatchProcessor implements BatchProcessor<TaskChatDto> {
    private final BatchRepositoryPort batchRepository;

    public TaskChatsBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }

    @Override
    public Class<TaskChatDto> getType() {
        return TaskChatDto.class;
    }

    @Override
    public ProcessResult process(List<TaskChatDto> batch) throws SQLException {
        BatchResultDto batchResultDto = batchRepository.taskChatsBatchWrite(batch);
        String mes = String
                .format("""
                        TaskChats поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultDto.getRowsUpdateOrInsert(),
                        batchResultDto.getRowsNotAffected(),
                        batchResultDto.getRowsUnknow(),
                        batchResultDto.getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
