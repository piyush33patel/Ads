package com.ads.analytics.service.pipeline.handlers;

import static com.ads.analytics.constant.GenericConstants.TOTAL_IMPRESSIONS_REPORTING;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.Number;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.WrapIdRevenueShare;
import com.ads.analytics.service.IReportingService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import com.ads.analytics.service.revenueshare.WrapIdRevenueShareService;
import com.ads.analytics.util.AnalyticsUtil;
import com.ads.analytics.util.DateUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class AppendSaasFeeHandler implements DataProcessingHandler {

  private final IReportingService totalImpressionsReporting;
  private final AnalyticsUtil analyticsUtil;
  private final WrapIdRevenueShareService wrapIdRevenueShareService;

  public AppendSaasFeeHandler(
      @Qualifier(TOTAL_IMPRESSIONS_REPORTING) IReportingService totalImpressionsReporting,
      AnalyticsUtil analyticsUtil, WrapIdRevenueShareService wrapIdRevenueShareService) {
    this.totalImpressionsReporting = totalImpressionsReporting;
    this.analyticsUtil = analyticsUtil;
    this.wrapIdRevenueShareService = wrapIdRevenueShareService;
  }

  @Override
  public void handle(DataProcessingContext context) {
    List<AnalyticsRowDto> currentRows = context.getRows();
    if (currentRows == null || currentRows.isEmpty()) {
      return;
    }

    QueryParams contextParams = context.getQueryParams();
    QueryParams queryParams = QueryParams.builder()
        .dateFrom(DateUtil.formatDateToString(contextParams.getDateFrom(), DateFormat.DEFAULT))
        .dateTo(DateUtil.formatDateToString(contextParams.getDateTo(), DateFormat.DEFAULT))
        .dimensions(List.of("month", "domain"))
        .metrics(List.of("impressions"))
        .filters(contextParams.getRawFilters())
        .build();

    List<AnalyticsRowDto> totalImpressions = totalImpressionsReporting.fetchReport(
        context.getDomainsPermitted(), queryParams).rows();
    analyticsUtil.addAttribute(currentRows, totalImpressions);

    List<WrapIdRevenueShare> revShares = wrapIdRevenueShareService.getRevenueShares(
        WrapperService.getWrapperIdsFromWrapper(context.getDomainsPermitted()));
    appendSaasFee(context.getRows(), totalImpressions, revShares, context.getDomainsPermitted());
  }

  private void appendSaasFee(List<AnalyticsRowDto> rows, List<AnalyticsRowDto> totalImpressions,
      List<WrapIdRevenueShare> shares, List<WrapperDto> wrappers) {
    Map<String, Float> domainToSaasFee = new HashMap<>();
    for (WrapperDto wrapper : wrappers) {
      for (WrapIdRevenueShare revenueShare : shares) {
        if (wrapper.getWrapperId().equals(revenueShare.getWrapId())) {
          domainToSaasFee.put(wrapper.getDisplayName(), revenueShare.getSaasFee());
        }
      }
    }

    for (AnalyticsRowDto row : rows) {
      for (AnalyticsRowDto impRow : totalImpressions) {
        if (row.getDomain().equals(impRow.getDomain()) && row.getMonth()
            .equals(impRow.getMonth())) {
          row.setImpressions(impRow.getImpressions());
          Float saasFeeRate = domainToSaasFee.get(row.getDomain());
          if (saasFeeRate == null) {
            // No revenue share configured for this domain
            continue;
          }
          double saasFee = (impRow.getImpressions() * saasFeeRate) / Number.ONE_THOUSAND;
          row.setSaasFees(saasFee);
        }
      }
    }
  }
}