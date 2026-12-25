package com.ads.analytics.service.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.hibernate.Session;
import org.springframework.stereotype.Service;

@Service
public class RdsManagerService {

  @PersistenceContext
  private EntityManager entityManager;

  public List<Map<String, String>> executeQueryAndConvertToMaps(String sql) {
    List<Map<String, String>> results = new ArrayList<>();

    try {
      // Unwrap Hibernate Session, then do JDBC work
      Session session = entityManager.unwrap(Session.class);
      session.doWork(connection -> {
        try (Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {

          ResultSetMetaData metaData = rs.getMetaData();
          int columnCount = metaData.getColumnCount();

          while (rs.next()) {
            Map<String, String> rowMap = new LinkedHashMap<>(); // preserve column order
            for (int i = 1; i <= columnCount; i++) {
              String columnName = metaData.getColumnLabel(i);
              Object value = rs.getObject(i);
              rowMap.put(columnName, value != null ? value.toString() : null);
            }
            results.add(rowMap);
          }
        }
      });
    } catch (Exception e) {
      throw new RuntimeException("Error executing query=" + ExceptionUtils.getStackTrace(e));
    }

    return results;
  }
}