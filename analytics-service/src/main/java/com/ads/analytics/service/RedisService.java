package com.ads.analytics.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

/**
 * Facade over Redis for cache and key-value operations.
 * Gracefully degrades when Redis is unavailable or cache is disabled —
 * all reads return empty and all writes are silently skipped.
 */
@Slf4j
@Service
public class RedisService {

  private final RedisTemplate<String, Object> redisTemplate;
  private final ObjectMapper objectMapper;

  @Value("${cache.enabled:true}")
  private boolean cacheEnabled;

  public RedisService(@Nullable RedisTemplate<String, Object> redisTemplate,
      ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
  }

  @PostConstruct
  public void init() {
    if (redisTemplate == null) {
      log.info("Redis is not configured — cache operations will be skipped");
      return;
    }
    if (!cacheEnabled) {
      log.info("Cache is disabled via configuration (cache.enabled=false)");
      return;
    }
    try {
      redisTemplate.getConnectionFactory().getConnection().ping();
      log.info("Redis connection established successfully");
    } catch (Exception e) {
      log.warn("Redis connection failed at startup, continuing without cache: {}", e.getMessage());
    }
  }

  public boolean isAvailable() {
    return cacheEnabled && redisTemplate != null;
  }

  public boolean isConnected() {
    if (!isAvailable()) {
      return false;
    }
    try {
      redisTemplate.getConnectionFactory().getConnection().ping();
      return true;
    } catch (Exception e) {
      log.warn("Redis connectivity check failed: {}", e.getMessage());
      return false;
    }
  }

  public void set(String key, Object value) {
    if (!isAvailable()) return;
    try {
      long start = System.currentTimeMillis();
      redisTemplate.opsForValue().set(key, value);
      log.debug("Redis SET [{}] took {}ms", key, System.currentTimeMillis() - start);
    } catch (Exception e) {
      log.warn("Redis SET [{}] failed, continuing without cache: {}", key, e.getMessage());
    }
  }

  public void set(String key, Object value, Duration ttl) {
    if (!isAvailable()) return;
    try {
      long start = System.currentTimeMillis();
      redisTemplate.opsForValue().set(key, value, ttl);
      log.debug("Redis SET [{}] ttl={}s took {}ms", key, ttl.getSeconds(),
          System.currentTimeMillis() - start);
    } catch (Exception e) {
      log.warn("Redis SET [{}] failed, continuing without cache: {}", key, e.getMessage());
    }
  }

  public <T> Optional<T> get(String key, Class<T> type) {
    if (!isAvailable()) return Optional.empty();
    try {
      long start = System.currentTimeMillis();
      Object value = redisTemplate.opsForValue().get(key);
      long elapsed = System.currentTimeMillis() - start;
      if (value == null) {
        log.debug("Redis GET [{}] MISS took {}ms", key, elapsed);
        return Optional.empty();
      }
      log.debug("Redis GET [{}] HIT took {}ms", key, elapsed);
      if (type.isInstance(value)) {
        return Optional.of(type.cast(value));
      }
      return Optional.of(objectMapper.convertValue(value, type));
    } catch (Exception e) {
      log.warn("Redis GET [{}] failed, continuing without cache: {}", key, e.getMessage());
      return Optional.empty();
    }
  }

  @SuppressWarnings("unchecked")
  public <T> Optional<T> get(String key) {
    if (!isAvailable()) return Optional.empty();
    try {
      long start = System.currentTimeMillis();
      Object value = redisTemplate.opsForValue().get(key);
      long elapsed = System.currentTimeMillis() - start;
      log.debug("Redis GET [{}] {} took {}ms", key, value == null ? "MISS" : "HIT", elapsed);
      return value == null ? Optional.empty() : Optional.of((T) value);
    } catch (Exception e) {
      log.warn("Redis GET [{}] failed, continuing without cache: {}", key, e.getMessage());
      return Optional.empty();
    }
  }

  public Boolean delete(String key) {
    if (!isAvailable()) return false;
    try {
      long start = System.currentTimeMillis();
      Boolean result = Boolean.TRUE.equals(redisTemplate.delete(key));
      log.debug("Redis DELETE [{}] result={} took {}ms", key, result,
          System.currentTimeMillis() - start);
      return result;
    } catch (Exception e) {
      log.warn("Redis DELETE [{}] failed, continuing without cache: {}", key, e.getMessage());
      return false;
    }
  }

  public Boolean hasKey(String key) {
    if (!isAvailable()) return false;
    try {
      long start = System.currentTimeMillis();
      Boolean result = Boolean.TRUE.equals(redisTemplate.hasKey(key));
      log.debug("Redis EXISTS [{}] result={} took {}ms", key, result,
          System.currentTimeMillis() - start);
      return result;
    } catch (Exception e) {
      log.warn("Redis EXISTS [{}] failed, continuing without cache: {}", key, e.getMessage());
      return false;
    }
  }

  public Boolean expire(String key, Duration ttl) {
    if (!isAvailable()) return false;
    try {
      long start = System.currentTimeMillis();
      Boolean result = Boolean.TRUE.equals(redisTemplate.expire(key, ttl));
      log.debug("Redis EXPIRE [{}] ttl={}s result={} took {}ms", key, ttl.getSeconds(), result,
          System.currentTimeMillis() - start);
      return result;
    } catch (Exception e) {
      log.warn("Redis EXPIRE [{}] failed, continuing without cache: {}", key, e.getMessage());
      return false;
    }
  }
}
