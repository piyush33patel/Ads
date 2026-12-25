package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_BROWSER_CATEGORY)
@Scope(PROTOTYPE)
public class BrowserCategoryDimension extends Dimension {

  public BrowserCategoryDimension() {
    this.definition = "CASE WHEN strpos(lower(browsercategory), 'chrome') > 0 THEN 'Google Chrome' "
        + "WHEN strpos(lower(browsercategory), 'google') > 0 THEN 'Google Chrome' "
        + "WHEN strpos(lower(browsercategory), 'safari') > 0 THEN 'Safari' "
        + "WHEN strpos(lower(browsercategory), 'facebook') > 0 THEN 'In-app browser' "
        + "WHEN strpos(lower(browsercategory), 'firefox') > 0 THEN 'Firefox' "
        + "WHEN strpos(lower(browsercategory), 'mozilla') > 0 THEN 'Firefox' "
        + "WHEN strpos(lower(browsercategory), 'edge') > 0 THEN 'Microsoft Edge' "
        + "WHEN strpos(lower(browsercategory), 'opera') > 0 THEN 'Opera' "
        + "ELSE 'Other' END";
    this.column = "browserCategory";
    this.label = "browserCategory";
  }
}