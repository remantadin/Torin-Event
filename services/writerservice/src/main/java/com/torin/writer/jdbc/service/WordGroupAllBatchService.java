package com.torin.writer.jdbc.service;

import java.sql.Array;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.torin.writer.dto.WordGroupAllDto;
import com.torin.writer.jdbc.port.JdbcQueryPort;

@Service
public class WordGroupAllBatchService {
    private final JdbcQueryPort jdbcQueryPort;

    public WordGroupAllBatchService(JdbcQueryPort jdbcQueryPort) {
        this.jdbcQueryPort = jdbcQueryPort;
    }

    public Map<Long, WordGroupAllDto> fetchWordGroupAllExisting(Set<Long> existingIds) {
        if (existingIds.isEmpty()) {
            return Map.of();
        }

        String sql = "SELECT * FROM base_group.word_group_all WHERE id_group = ANY(?)";

        List<WordGroupAllDto> result = jdbcQueryPort.query(con -> {
            PreparedStatement ps = con.prepareStatement(sql);
            Array sqlArray = con.createArrayOf("bigint", existingIds.toArray(new Long[0]));
            ps.setArray(1, sqlArray);
            return ps;
        }, (rm, numRow) -> new WordGroupAllDto(
                rm.getLong("id"),
                rm.getLong("id_group"),
                rm.getString("info_group"),
                rm.getString("title_group"),
                rm.getString("find_group"),
                rm.getString("hash_group"),
                rm.getLong("id_user_join"),
                rm.getInt("type"),
                rm.getLong("handlers_id"),
                rm.getTimestamp("last_handle") != null ? rm.getTimestamp("last_handle").toInstant() : null,
                rm.getInt("total_send_request"),
                rm.getInt("total_detect_private"),
                rm.getLong("linked_id"),
                rm.getLong("participants_count"),
                rm.getTimestamp("created_date") != null ? rm.getTimestamp("created_date").toInstant() : null,
                rm.getString("flags"),
                rm.getString("flags2"),
                rm.getTimestamp("updated_at") != null ? rm.getTimestamp("updated_at").toInstant() : null));

        return result.stream().collect(Collectors.toMap(WordGroupAllDto::getIdGroup, Function.identity()));
    }
}
