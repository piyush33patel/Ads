package com.ads.analytics.util;

import java.lang.reflect.Field;

public class GenericUtil {

  @SuppressWarnings("unchecked")
  public static <T> T merge(T first, T second) {
    if (first == null) {
      return second;
    }
    if (second == null) {
      return first;
    }
    try {
      Class<?> clazz = first.getClass();
      T result = (T) clazz.getDeclaredConstructor().newInstance();

      for (Field field : clazz.getDeclaredFields()) {
        field.setAccessible(true);
        Object value1 = field.get(first);
        Object value2 = field.get(second);
        Object finalValue = (value1 != null) ? value1 : value2;
        field.set(result, finalValue);
      }
      return result;
    } catch (Exception e) {
      throw new RuntimeException("Failed to merge objects", e);
    }
  }

  @SuppressWarnings("unchecked")
  public static <T> T add(T first, T second) {
    if (first == null) {
      return second;
    }
    if (second == null) {
      return first;
    }
    try {
      Class<?> clazz = first.getClass();
      T result = (T) clazz.getDeclaredConstructor().newInstance();

      for (Field field : clazz.getDeclaredFields()) {
        field.setAccessible(true);
        Object value1 = field.get(first);
        Object value2 = field.get(second);
        if (value1 instanceof Integer && value2 instanceof Integer) {
          field.set(result, (Integer) value1 + (Integer) value2);
        }
        else if (value1 instanceof Long && value2 instanceof Long) {
          field.set(result, (Long) value1 + (Long) value2);
        }
        else if (value1 instanceof Float && value2 instanceof Float) {
          field.set(result, (Float) value1 + (Float) value2);
        }
        else if (value1 instanceof Double && value2 instanceof Double) {
          field.set(result, (Double) value1 + (Double) value2);
        } else {
          field.set(result, value2);
        }
      }
      return result;
    } catch (Exception e) {
      throw new RuntimeException("Failed to merge objects", e);
    }
  }

}