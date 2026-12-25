package com.ads.analytics.dto;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SheetsExportRequestDto {

  private String correlationId;
  private List<SheetsColumnDto> columns;

  @Data
  @NoArgsConstructor
  public static class SheetsColumnDto {

    private String key;
    private String label;
  }
}
