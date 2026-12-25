package com.ads.analytics.model.dimension;

import com.ads.analytics.constant.FieldAttribute;
import com.ads.analytics.model.Field;
import java.util.Map;
import java.util.Objects;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

/**
 * A dimension can be represented by:
 *  1) <definition> AS <label | column | definition>
 *  2)<table_alias.definition> AS <label | column | definition>
 *    definition = the SQL statement that represents the query statement of the dimension
 *    label = the alias that is to be set to the
 *    dimension column = the corresponding column in the actual table
 *    table_alias = the table name which is to be aliased for the column name
 *    field_attribute = the field/attribute that is to be considered while creating SQL query
 */

@Slf4j
@ToString(callSuper = true)
public class Dimension extends Field {

  private FieldAttribute fieldAttribute;

  private String getField() {
    if (Objects.nonNull(fieldAttribute)) {
      if (fieldAttribute.equals(FieldAttribute.COLUMN)) {
        return column;
      }
      if (fieldAttribute.equals(FieldAttribute.LABEL)) {
        return label;
      }
      if (fieldAttribute.equals(FieldAttribute.DEFINITION)) {
        return definition;
      }
    }
    return definition;
  }

  private String getAlias() {
    if (Objects.nonNull(label)) {
      return label;
    }
    if (Objects.nonNull(column)) {
      return column;
    }
    return definition;
  }

  public String toSelect() {
    if (Objects.nonNull(tableAlias)) {
      return String.format("%s.%s AS \"%s\"", tableAlias, this.definition, getAlias());
    }
    return String.format("%s AS \"%s\"", this.definition, getAlias());
  }

  public String toSelect(Map<String, Object> params) {
    return toSelect();
  }

  public String toGroupBy() {
    if (Objects.nonNull(tableAlias)) {
      return String.format("%s.%s", tableAlias, getField());
    }
    return String.format("%s", getField());
  }
}