package com.ads.analytics.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class WrapperIdUpdatedEvent extends ApplicationEvent {

  private final String oldWrapperId;
  private final String newWrapperId;

  public WrapperIdUpdatedEvent(Object source, String oldWrapperId, String newWrapperId) {
    super(source);
    this.oldWrapperId = oldWrapperId;
    this.newWrapperId = newWrapperId;
  }
}