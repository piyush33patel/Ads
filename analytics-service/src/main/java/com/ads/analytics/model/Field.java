package com.ads.analytics.model;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class Field {

  protected String column;
  protected String definition;
  protected String label;
  protected String tableAlias;

}