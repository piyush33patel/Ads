package com.ads.analytics.util;

import com.ads.analytics.dto.UrlConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import org.apache.commons.lang3.exception.ExceptionUtils;

@Converter
public class UrlConfigListConverter implements AttributeConverter<List<UrlConfig>, String> {

  private static final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public String convertToDatabaseColumn(List<UrlConfig> attribute) {
    if (attribute == null) {
      return null;
    }
    try {
      return objectMapper.writeValueAsString(attribute);
    } catch (IOException e) {
      // Consider logging the exception
      throw new IllegalArgumentException(
          "Error converting list to JSON, exception=" + ExceptionUtils.getStackTrace(e));
    }
  }

  @Override
  public List<UrlConfig> convertToEntityAttribute(String dbData) {
    if (dbData == null || dbData.isEmpty()) {
      return Collections.emptyList();
    }
    try {
      return objectMapper.readValue(dbData, new TypeReference<List<UrlConfig>>() {
      });
    } catch (IOException e) {
      // Consider logging the exception
      throw new IllegalArgumentException(
          "Error converting JSON to list, exception={}" + ExceptionUtils.getStackTrace(e));
    }
  }
}
