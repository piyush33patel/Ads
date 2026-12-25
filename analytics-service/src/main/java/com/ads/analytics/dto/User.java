package com.ads.analytics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class User {

  private String email;
  @JsonProperty("isAdmin")
  private boolean isAdmin;
  private List<String> domains;
  private List<String> clients;
  private Map<String, List<String>> emailDomainMapping;
  private Map<String, List<Map<String, String>>> reportFilterOptions;
}