package com.ads.analytics.dto;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SheetsExportValuesRequestDto {

  private String title;
  private List<List<Object>> metadata;
  private List<Object> headers;
  private List<List<Object>> rows;
}
