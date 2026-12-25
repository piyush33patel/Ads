package com.ads.analytics.validation;

import com.ads.analytics.constant.FilterType;
import com.ads.analytics.dto.Filter;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class FilterValidator implements ConstraintValidator<ValidFilter, Filter> {

  @Override
  public boolean isValid(Filter filter, ConstraintValidatorContext context) {
    if (filter == null || filter.getFilterType() == null) {
      return true;
    }

    FilterType type;
    try {
      type = FilterType.fromValue(filter.getFilterType());
    } catch (IllegalArgumentException e) {
      context.disableDefaultConstraintViolation();
      context.buildConstraintViolationWithTemplate("Unknown operator: " + filter.getFilterType())
          .addPropertyNode("operator").addConstraintViolation();
      return false;
    }

    boolean valid = true;
    context.disableDefaultConstraintViolation();

    switch (type) {
      case IS_ANY_OF, IS_NONE_OF -> {
        if (filter.getSelectFromList() == null || filter.getSelectFromList().isEmpty()) {
          context.buildConstraintViolationWithTemplate(
                  "values must not be empty when operator is " + type.getValue())
              .addPropertyNode("values").addConstraintViolation();
          valid = false;
        }
      }
      case CONTAINS, DOES_NOT_CONTAINS -> {
        if (filter.getPattern() == null || filter.getPattern().isBlank()) {
          context.buildConstraintViolationWithTemplate(
                  "pattern must not be empty when operator is " + type.getValue())
              .addPropertyNode("pattern").addConstraintViolation();
          valid = false;
        }
      }
    }

    return valid;
  }
}