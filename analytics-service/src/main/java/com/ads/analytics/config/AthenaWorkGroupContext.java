package com.ads.analytics.config;

public class AthenaWorkGroupContext {
  private static final ThreadLocal<String> WORKGROUP_CONTEXT = new ThreadLocal<>();

  public static void setWorkGroup(String workGroup) {
    WORKGROUP_CONTEXT.set(workGroup);
  }

  public static String getWorkGroup() {
    return WORKGROUP_CONTEXT.get();
  }

  public static void clear() {
    WORKGROUP_CONTEXT.remove();
  }
}
