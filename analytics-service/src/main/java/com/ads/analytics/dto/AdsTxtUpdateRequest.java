package com.ads.analytics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AdsTxtUpdateRequest {

  @NotBlank
  private String content;
}