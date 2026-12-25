package com.ads.analytics.service.util;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DatabaseService {

  private final JdbcTemplate jdbcTemplate;

  public DatabaseService(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public List<Map<String, Object>> getRows(String sqlQuery) {
    return jdbcTemplate.query(sqlQuery, new RowMapper<Map<String, Object>>() {
      @Override
      public Map<String, Object> mapRow(ResultSet rs, int rowNum) {
        try {
          int columnCount = rs.getMetaData().getColumnCount();
          return IntStream.rangeClosed(1, columnCount)
              .boxed()
              .collect(Collectors.toMap(
                  i -> {
                    try {
                      return rs.getMetaData().getColumnName(i);
                    } catch (SQLException e) {
                      throw new RuntimeException(
                          "Error retrieving column name, exception=" + ExceptionUtils.getStackTrace(
                              e));
                    }
                  },
                  i -> {
                    try {
                      return rs.getObject(i);
                    } catch (SQLException e) {
                      throw new RuntimeException("Error retrieving column value, exception={}"
                          + ExceptionUtils.getStackTrace(e));
                    }
                  }
              ));
        } catch (SQLException e) {
          throw new RuntimeException("Error mapping row", e);
        }
      }
    });
  }

  public void bulkInsert(String tableName, List<Map<String, Object>> rows, int batchSize) {
    if (rows == null || rows.isEmpty()) {
      return;
    }

    List<String> columns = rows.getFirst().keySet().stream().toList();
    String colNames = String.join(", ", columns);
    String rowPlaceholders =
        "(" + columns.stream().map(c -> "?").collect(Collectors.joining(", ")) + ")";
    String updates = columns.stream()
        .map(col -> col + " = VALUES(" + col + ")")
        .collect(Collectors.joining(", "));

    for (int start = 0; start < rows.size(); start += batchSize) {
      int end = Math.min(start + batchSize, rows.size());
      List<Map<String, Object>> batch = rows.subList(start, end);

      String allPlaceholders = String.join(", ",
          Collections.nCopies(batch.size(), rowPlaceholders));
      String sql = "INSERT INTO " + tableName + " (" + colNames + ") VALUES " + allPlaceholders +
          " ON DUPLICATE KEY UPDATE " + updates;
      Object[] params = batch.stream()
          .flatMap(row -> columns.stream().map(row::get))
          .toArray();

      jdbcTemplate.update(sql, params);
      log.info("Processed {} rows of the table={}", Math.min(start + batchSize, rows.size()),
          tableName);
    }
  }

  public void bulkDelete(String tableName, List<Map<String, Object>> conditions) {
    if (conditions.isEmpty()) {
      return;
    }

    String whereClause = conditions.stream()
        .map(condition -> condition.entrySet().stream()
            .map(entry -> entry.getKey() + "='" + entry.getValue() + "'")
            .collect(Collectors.joining(" AND ")))
        .collect(Collectors.joining(" OR "));

    String sql = "DELETE FROM " + tableName + " WHERE " + whereClause;
    jdbcTemplate.update(sql);
  }

}