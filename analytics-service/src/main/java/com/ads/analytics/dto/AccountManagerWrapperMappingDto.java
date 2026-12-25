package com.ads.analytics.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
public class AccountManagerWrapperMappingDto {

  @NotNull
  private String email;
  @NotNull
  private String name;
  private List<String> clients;
  private List<String> domainDisplayNames;
}
