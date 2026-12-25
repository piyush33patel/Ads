package com.ads.analytics.dto;

import java.util.List;
import lombok.Data;

@Data
public class EmailDomainMappingDto {

  private String email;
  private List<String> domains;
  private String domain;
}
