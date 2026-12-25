package com.ads.analytics.util;

import com.ads.analytics.dto.AnalyticsRowDto;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class DataMassagerUtil {

  public static List<AnalyticsRowDto> toListOfAnalyticsRowDto(List<Map<String, String>> list) {
    return list.stream()
        .map(AnalyticsRowDto::new)
        .collect(Collectors.toList());
  }

  public static List<Map<String, Object>> convertList(List<Map<String, String>> input) {
    if (input == null) {
      return Collections.emptyList();
    }
    return input.stream()
        .map(map -> map.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> (Object) e.getValue(),
                (a, b) -> b,
                LinkedHashMap::new
            )))
        .collect(Collectors.toList());
  }

  public static List<Map<String, String>> remapKeys(List<Map<String, String>> input,
      Map<String, String> mapping) {
    if (input == null) {
      return Collections.emptyList();
    }
    return input.stream()
        .map(row -> row.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> mapping.getOrDefault(entry.getKey(), entry.getKey()),
                Entry::getValue,
                (a, b) -> b,
                LinkedHashMap::new
            ))
        )
        .collect(Collectors.toList());
  }
}