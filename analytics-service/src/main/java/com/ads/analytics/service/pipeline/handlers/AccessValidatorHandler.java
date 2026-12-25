package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.constant.SecretDimension;
import com.ads.analytics.constant.SecretMetric;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.service.EmailDomainService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Component
public class AccessValidatorHandler implements DataProcessingHandler {

  private final String ADMIN = "admin";
  private final EmailDomainService emailDomainService;
  private final WrapperService wrapperService;

  public AccessValidatorHandler(EmailDomainService emailDomainService,
      WrapperService wrapperService) {
    this.emailDomainService = emailDomainService;
    this.wrapperService = wrapperService;
  }

  @Override
  public void handle(DataProcessingContext context) {
    Boolean isAdmin = context.getIsAdmin();
    String requestEmail = context.getRequestEmail();
    String pathEmail = context.getPathEmail();
    QueryParams queryParams = context.getQueryParams();

    if (!isAdmin && !requestEmail.equals((pathEmail))) {
      // if the user making a request is not admin, then they must have the
      // email in the token equal to that in the path variable
      String message = "%s is not authorized to access resources of %s";
      message = String.format(message, requestEmail, pathEmail);
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, message);
    }

    if (!isAdmin && hasSecretFields(queryParams.getMetrics(), queryParams.getDimensions())) {
      String message = "%s is not authorized to access these metrics";
      message = String.format(message, requestEmail);
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, message);
    }
    if (pathEmail.equals(ADMIN)) {
      context.setDomainsPermitted(wrapperService.getAllWrappers());
    } else {
      context.setDomainsPermitted(emailDomainService.getWrapperByEmail(pathEmail));
    }
    log.info("The permitted domains={}",
        context.getDomainsPermitted().stream().map(WrapperDto::getDisplayName).toList());
  }

  private boolean hasSecretFields(List<String> metrics, List<String> dimensions) {
    Set<String> secretMetrics = Arrays.stream(SecretMetric.values())
        .map(SecretMetric::getValue)
        .collect(Collectors.toSet());
    Set<String> secretDimensions = Arrays.stream(SecretDimension.values())
        .map(SecretDimension::getValue)
        .collect(Collectors.toSet());

    for (String metric : metrics) {
      if (secretMetrics.contains(metric)) {
        return true;
      }
    }
    for (String dimension : dimensions) {
      if (secretDimensions.contains(dimension)) {
        return true;
      }
    }
    return false;
  }
}