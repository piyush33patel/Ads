package com.ads.analytics.service.pipeline;

import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DataProcessingPipeline {

  private final List<DataProcessingHandler> handlers = new ArrayList<>();

  public DataProcessingPipeline addHandler(DataProcessingHandler handler) {
    this.handlers.add(handler);
    return this;
  }

  public void execute(DataProcessingContext context) {
    for (DataProcessingHandler handler : handlers) {
      log.info("About to process the handler={}", handler.getClass().getName());
      handler.handle(context);
    }
  }
}