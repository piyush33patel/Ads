package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.service.ReportHistoryComposite;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FetchReportsFromHistoryHandler implements DataProcessingHandler {

  private final ReportHistoryComposite historyComposite;

  public FetchReportsFromHistoryHandler(ReportHistoryComposite historyComposite) {
    this.historyComposite = historyComposite;
  }

  @Override
  public void handle(DataProcessingContext context) {
    List<AnalyticsRowDto> rows = historyComposite.fetchFromHistory(
        context.getQueryExecutionIds(), context.getDomainsPermitted());
    context.setRows(rows);
  }
}
