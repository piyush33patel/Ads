package com.ads.analytics.util;

import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.factory.DimensionFactory;
import com.ads.analytics.model.Field;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AnalyticsUtil {

  private final DimensionFactory factory;
  private final ObjectMapper mapper;
  private static final ReportType[] REPORTS = {ReportType.ADX, ReportType.PREBID};

  public AnalyticsUtil(DimensionFactory dimensionFactory, ObjectMapper mapper) {
    this.factory = dimensionFactory;
    this.mapper = mapper;
  }

  public String getRowHashCode(AnalyticsRowDto row) {
    Map<String, String> map = new TreeMap<>();

    try {
      // Convert object to JSON string
      String json = mapper.writeValueAsString(row);

      // Parse JSON back into JsonNode
      JsonNode node = mapper.readTree(json);

      // Iterate over field names (keys)
      Iterator<String> fieldNames = node.fieldNames();
      while (fieldNames.hasNext()) {
        String key = fieldNames.next();
        try {
          for (ReportType reportType : REPORTS) {
            Set<Class<? extends Field>> set = factory.getReportTypeFields().get(reportType);
            for (Class<? extends Field> dimensionClass : set) {
              Field fieldInstance = dimensionClass.getDeclaredConstructor().newInstance();
              if (fieldInstance.getLabel().equals(key)) {
                map.put(key, node.get(key).toString());
                break;
              }
            }
          }
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException ignored) {
          // Continue to next field class if instantiation fails
        }

      }
    } catch (JsonProcessingException ignored) {

    }
    StringBuilder str = new StringBuilder();
    for (Map.Entry<String, String> it : map.entrySet()) {
      str.append(it.getValue() != null ? it.getValue().toLowerCase() : "").append("&");
    }
    return str.toString();
  }

  public void addAttribute(List<AnalyticsRowDto> dataset, List<AnalyticsRowDto> attributeList) {
    if (Objects.isNull(dataset) || Objects.isNull(attributeList)) {
      return;
    }
    if (dataset.isEmpty() || attributeList.isEmpty()) {
      return;
    }

    Map<String, AnalyticsRowDto> map = new HashMap<>();
    for (AnalyticsRowDto analyticsRowDto : attributeList) {
      map.put(getRowHashCode(analyticsRowDto), analyticsRowDto);
    }

    for (int i = 0; i < dataset.size(); i++) {
      String hashCode = getRowHashCode(dataset.get(i));
      AnalyticsRowDto attribute = map.get(hashCode);
      if (Objects.nonNull(attribute)) {
        dataset.set(i, GenericUtil.merge(dataset.get(i), attribute));
      }
    }
  }

  public List<AnalyticsRowDto> fuseReports(List<AnalyticsRowDto> datasetOne,
      List<AnalyticsRowDto> datasetTwo) {
    if (Objects.isNull(datasetOne) || datasetOne.isEmpty()) {
      return datasetTwo;
    }
    if (Objects.isNull(datasetTwo) || datasetTwo.isEmpty()) {
      return datasetOne;
    }

    int datasetOneSize = datasetOne.size(), datasetTwoSize = datasetTwo.size();
    List<AnalyticsRowDto> fused = new ArrayList<>();
    boolean[] isDatasetOneFused = new boolean[datasetOneSize];
    boolean[] isDatasetTwoFused = new boolean[datasetTwoSize];
    Map<String, AnalyticsRowDto> mapDatasetOne = new HashMap<>();
    Map<String, Integer> mapDatasetOneIdx = new HashMap<>();
    // populate datasetOne in the map
    for (int i = 0; i < datasetOneSize; i++) {
      String hashCode = getRowHashCode(datasetOne.get(i));
      mapDatasetOne.put(hashCode, datasetOne.get(i));
      mapDatasetOneIdx.put(hashCode, i);
    }

    for (int i = 0; i < datasetTwoSize; i++) {
      AnalyticsRowDto currentDatasetTwo = datasetTwo.get(i);
      String hashCode = getRowHashCode(currentDatasetTwo);
      AnalyticsRowDto currentDatasetOne = mapDatasetOne.get(hashCode);
      if (Objects.nonNull(currentDatasetOne)) {
        AnalyticsRowDto mergedRow = GenericUtil.add(currentDatasetOne, currentDatasetTwo);
        isDatasetOneFused[mapDatasetOneIdx.get(hashCode)] = true;
        isDatasetTwoFused[i] = true;
        fused.add(mergedRow);
      }
    }
    for (int i = 0; i < datasetOneSize; i++) {
      if (!isDatasetOneFused[i]) {
        fused.add(datasetOne.get(i));
      }
    }
    for (int i = 0; i < datasetTwoSize; i++) {
      if (!isDatasetTwoFused[i]) {
        fused.add(datasetTwo.get(i));
      }
    }

    return fused;
  }

}