package com.neovhr.security.permission;

public final class DataPermissionContext {
  private static final ThreadLocal<String> SQL_HOLDER = new ThreadLocal<>();

  private DataPermissionContext() {}

  public static void set(String sql) {
    SQL_HOLDER.set(sql);
  }

  public static String get() {
    return SQL_HOLDER.get();
  }

  public static void clear() {
    SQL_HOLDER.remove();
  }
}
