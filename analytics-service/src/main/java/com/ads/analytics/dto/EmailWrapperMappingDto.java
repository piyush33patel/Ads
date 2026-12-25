package com.ads.analytics.dto;

import java.util.List;
import lombok.Data;

@Data
public class EmailWrapperMappingDto {

  private String email;
  private List<String> domainDisplayNames;
}