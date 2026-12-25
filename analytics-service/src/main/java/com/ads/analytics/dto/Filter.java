package com.ads.analytics.dto;

import com.ads.analytics.validation.ValidFilter;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
@ValidFilter
public class Filter implements Cloneable {

  @JsonProperty("dimension")
  private String dimension;

  @JsonProperty("operator")
  private String filterType;

  @JsonProperty("pattern")
  private String pattern;

  @JsonProperty("values")
  private List<String> selectFromList;

  @Override
  public Filter clone() {
    try {
      Filter cloned = (Filter) super.clone();
      // Deep copy the list to avoid shared references
      if (this.selectFromList != null) {
        cloned.selectFromList = new ArrayList<>(this.selectFromList);
      }
      return cloned;
    } catch (CloneNotSupportedException e) {
      // This should never happen since we implement Cloneable
      throw new AssertionError("Clone not supported", e);
    }
  }
} 