package com.torin.writer.contracts;

import java.sql.SQLException;
import java.util.List;

import com.torin.writer.model.ProcessResult;


public interface BatchProcessor<T> {
    ProcessResult process(List<T> batch) throws SQLException;
    Class<T> getType();
}