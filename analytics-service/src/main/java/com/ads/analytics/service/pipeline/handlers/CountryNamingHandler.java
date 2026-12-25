package com.ads.analytics.service.pipeline.handlers;

import static com.ads.analytics.constant.BeanName.ADX_DIMENSION_COUNTRY;

import com.ads.analytics.constant.CountryConstant;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.model.dimension.adx.CountryDimension;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import com.ads.analytics.util.GenericUtil;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CountryNamingHandler implements DataProcessingHandler {

  private static final String OTHERS = "Others";

  @Qualifier(ADX_DIMENSION_COUNTRY)
  @Autowired
  CountryDimension countryDimension;

  @Override
  public void handle(DataProcessingContext context) {
    if(!context.getQueryParams().getDimensions().contains(countryDimension.getLabel())) {
      log.info("Country Dimensions is not needed");
      return;
    }
    List<AnalyticsRowDto> rows = context.getRows();

    // calculate sum of others-country
    AnalyticsRowDto others = null;
    for (AnalyticsRowDto row : rows) {
      row.setCountry(CountryConstant.getCountryName(row.getCountry(), OTHERS));
      if (row.getCountry().equals(OTHERS)) {
        if (Objects.isNull(others)) {
          others = row;
        } else {
          others = GenericUtil.add(others, row);
        }
      }
    }

    // remove all others-country
    int idx = 0;
    while (idx < rows.size()) {
      String country = rows.get(idx).getCountry();
      if (country.equals(OTHERS)) {
        rows.remove(rows.get(idx));
      } else {
        idx++;
      }
    }

    // add the summed-others-country row
    if(Objects.nonNull(others)) {
      rows.add(others);
    }
  }
}