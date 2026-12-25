package com.ads.analytics.factory;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.ReportType;
import com.ads.analytics.model.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class FieldFactory {

  private final Map<ReportType, Set<Class<? extends Field>>> REPORT_TYPE_FIELDS = new HashMap<>();
  private final ApplicationContext context;

  public FieldFactory(ApplicationContext context) {
    this.context = context;
  }

  public FieldFactory init(ReportType reportType,
      Set<Class<? extends Field>> supportedFieldClasses) {
    REPORT_TYPE_FIELDS.put(reportType, supportedFieldClasses);
    return this;
  }

  public Field getReportTypeFieldInstance(String fieldName, ReportType reportType) {
    Set<Class<? extends Field>> supportedFieldClasses = REPORT_TYPE_FIELDS.getOrDefault(reportType,
        Collections.emptySet());

    for (Class<? extends Field> fieldClass : supportedFieldClasses) {
      // get Spring-managed bean instead of "new"
      Field fieldInstance = context.getBean(fieldClass);
      if (fieldInstance.getLabel().equals(fieldName)) {
        return fieldInstance;
      }
    }

    for (Class<? extends Field> fieldClass : supportedFieldClasses) {
      Field fieldInstance = context.getBean(fieldClass);
      if (fieldInstance.getLabel().equals(fieldName)) {
        return fieldInstance;
      }
    }

    throw new IllegalArgumentException("Field '" + fieldName +
        "' is not supported for report type '" + reportType + "'");
  }

  public Map<ReportType, Set<Class<? extends Field>>> getReportTypeFields() {
    return REPORT_TYPE_FIELDS;
  }
} 