package com.ads.analytics.config.filter;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.turbo.TurboFilter;
import ch.qos.logback.core.spi.FilterReply;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;

/**
 * Caps runaway repetitive logging: for each distinct {@code (logger + raw message format)} at
 * {@code WARN}+, at most {@code maxPerWindow} events pass per {@code windowMs}; further identical
 * events in the window are dropped. Lower levels pass through untouched. Guards against log storms
 * like the 2026-06-19 incident (a dead Firehose pool threw on every request, ~15M lines / ~339 GB
 * in 5 minutes); keying on the format rather than the formatted message keeps the error visible as
 * a trickle instead of flooding CloudWatch.
 *
 * <p>WARN+ sites must use parameterized logging ({@code log.warn("failed for {}", id, e)}), not
 * concatenation: a concatenated message is a fresh key per value, defeating throttling and growing
 * the key map unbounded. The map is capped at {@code maxKeys} as a backstop — once full, expired
 * keys are pruned and any further new key is denied.
 *
 * <p>Suppression is observable: the filter logs one line when throttling first engages for a key and
 * a "suppressed N events" summary when the window rolls over. Those meta-lines route back through the
 * filter (so they cannot re-storm), but its own logger is exempt from the {@code maxKeys} cap.
 */
public class RateLimitingTurboFilter extends TurboFilter {

  private static final org.slf4j.Logger META_LOG =
      LoggerFactory.getLogger(RateLimitingTurboFilter.class);
  private static final String SELF = RateLimitingTurboFilter.class.getName();

  private int maxPerWindow = 60;
  private long windowMs = 60_000L;
  private int maxKeys = 5_000;

  private final ConcurrentHashMap<String, Window> counters = new ConcurrentHashMap<>();
  private final AtomicLong lastPruneAt = new AtomicLong(0L);

  @Override
  public FilterReply decide(Marker marker, Logger logger, Level level, String format,
      Object[] params, Throwable t) {
    if (level == null || format == null || !level.isGreaterOrEqual(Level.WARN)) {
      return FilterReply.NEUTRAL;
    }
    String key = logger.getName() + '|' + format;
    long now = System.currentTimeMillis();

    Window window = counters.get(key);
    if (window == null) {
      // Bound the map. The filter's own meta-logger is exempt so its warnings can always be
      // recorded (and are bounded anyway — a handful of constant formats).
      boolean isSelf = logger.getName().equals(SELF);
      if (!isSelf && counters.size() >= maxKeys) {
        // Pruning is an O(n) scan, so cap it to once per window: during a distinct-format fan-out
        // (every event a fresh key) this keeps overflow handling O(1) per event — we just DENY.
        long last = lastPruneAt.get();
        if (now - last >= windowMs && lastPruneAt.compareAndSet(last, now)) {
          pruneExpired(now);
        }
        if (counters.size() >= maxKeys) {
          return FilterReply.DENY;
        }
      }
      window = counters.computeIfAbsent(key, k -> new Window(now));
    }

    Result r = window.record(now);
    if (r.suppressedOnRollover > 0) {
      META_LOG.warn("log throttle: suppressed {} events for [{}] in the previous {}ms window",
          r.suppressedOnRollover, key, windowMs);
    }
    if (r.throttlingEngaged) {
      META_LOG.warn("log throttle: rate limit hit for [{}] (>{} events/{}ms); further identical "
          + "events are being suppressed this window", key, maxPerWindow, windowMs);
    }
    return r.allowed ? FilterReply.NEUTRAL : FilterReply.DENY;
  }

  /** Drops entries whose window has expired. */
  private void pruneExpired(long now) {
    counters.values().removeIf(w -> w.isExpired(now));
  }

  /** Fixed-window counter for a single message key. */
  private final class Window {
    private long windowStart;
    private int count;
    private boolean engagedThisWindow;

    Window(long now) {
      this.windowStart = now;
    }

    synchronized Result record(long now) {
      int suppressedOnRollover = 0;
      if (now - windowStart >= windowMs) {
        suppressedOnRollover = Math.max(0, count - maxPerWindow);
        windowStart = now;
        count = 0;
        engagedThisWindow = false;
      }
      count++;
      boolean allowed = count <= maxPerWindow;
      boolean throttlingEngaged = false;
      if (!allowed && !engagedThisWindow) {
        engagedThisWindow = true;
        throttlingEngaged = true;
      }
      return new Result(allowed, throttlingEngaged, suppressedOnRollover);
    }

    synchronized boolean isExpired(long now) {
      return now - windowStart >= windowMs;
    }
  }

  /** Outcome of recording one event, used to drive the meta-logging in {@link #decide}. */
  private static final class Result {
    final boolean allowed;
    final boolean throttlingEngaged;
    final int suppressedOnRollover;

    Result(boolean allowed, boolean throttlingEngaged, int suppressedOnRollover) {
      this.allowed = allowed;
      this.throttlingEngaged = throttlingEngaged;
      this.suppressedOnRollover = suppressedOnRollover;
    }
  }

  public void setMaxPerWindow(int maxPerWindow) {
    this.maxPerWindow = maxPerWindow;
  }

  public void setWindowMs(long windowMs) {
    this.windowMs = windowMs;
  }

  public void setMaxKeys(int maxKeys) {
    this.maxKeys = maxKeys;
  }
}
