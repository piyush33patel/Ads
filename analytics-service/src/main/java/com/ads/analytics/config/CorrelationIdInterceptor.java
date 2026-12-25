package com.ads.analytics.config;

import static com.ads.analytics.constant.GenericConstants.CORRELATION_ID;

import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class CorrelationIdInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
      @Nullable Object handler)
      throws Exception {
    String correlationId = UUID.randomUUID().toString();
    request.setAttribute(CORRELATION_ID, correlationId);
    response.setHeader(CORRELATION_ID, correlationId);
    MDC.put(CORRELATION_ID, correlationId);
    return true;
  }

  @Override
  public void afterCompletion(@Nullable HttpServletRequest request,
      @Nullable HttpServletResponse response, @Nullable Object handler, Exception ex)
      throws Exception {
    MDC.remove(CORRELATION_ID);
  }
}