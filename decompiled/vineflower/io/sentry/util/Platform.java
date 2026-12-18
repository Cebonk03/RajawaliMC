package io.sentry.util;

import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class Platform {
   private static boolean isAndroid;

   public static boolean isAndroid() {
      return isAndroid;
   }

   public static boolean isJvm() {
      return !isAndroid;
   }

   static {
      try {
         isAndroid = "The Android Project".equals(System.getProperty("java.vendor"));
      } catch (Exception e) {
         isAndroid = false;
      }
   }
}
