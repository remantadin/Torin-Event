package com.torin.writer.kafka.batch.processor;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.torin.writer.contracts.BatchProcessor;
import com.torin.writer.dto.BatchResultUser;
import com.torin.writer.dto.UserDto;
import com.torin.writer.jdbc.port.BatchRepositoryPort;
import com.torin.writer.model.ProcessResult;

@Service
public class UserBatchProcessor implements BatchProcessor<UserDto> {
    private final BatchRepositoryPort batchRepository;

    public UserBatchProcessor(BatchRepositoryPort batchRepository) {
        this.batchRepository = batchRepository;
    }

    @Override
    public Class<UserDto> getType() {
        return UserDto.class;
    }

    @Override
    public ProcessResult process(List<UserDto> batch) throws SQLException {
        BatchResultUser batchResultUser = batchRepository.userBatchWrite(batch);
        String mes = String
                .format("""
                        User поступило %s [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s],
                        из них UserChanged [InsertOrUpdate = %s, notAffected = %s, unknow = %s, failed = %s]
                        """,
                        batch.size(),
                        batchResultUser.user().getRowsUpdateOrInsert(),
                        batchResultUser.user().getRowsNotAffected(),
                        batchResultUser.user().getRowsUnknow(),
                        batchResultUser.user().getRowsFailed(),
                        batchResultUser.userChanged().getRowsUpdateOrInsert(),
                        batchResultUser.userChanged().getRowsNotAffected(),
                        batchResultUser.userChanged().getRowsUnknow(),
                        batchResultUser.userChanged().getRowsFailed());
        return new ProcessResult(mes, batch.size());
    }
}
