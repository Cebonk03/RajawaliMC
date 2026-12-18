package io.sentry.util;

import java.util.Locale;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class StringUtils {
   private StringUtils() {
   }

   @Nullable
   public static String getStringAfterDot(@Nullable String str) {
      if (str != null) {
         int lastDotIndex = str.lastIndexOf(".");
         return lastDotIndex >= 0 && str.length() > lastDotIndex + 1 ? str.substring(lastDotIndex + 1) : str;
      } else {
         return null;
      }
   }

   @Nullable
   public static String capitalize(@Nullable String str) {
      return str != null && !str.isEmpty() ? str.substring(0, 1).toUpperCase(Locale.ROOT) + str.substring(1).toLowerCase(Locale.ROOT) : str;
   }

   @Nullable
   public static String removeSurrounding(@Nullable String str, @Nullable String delimiter) {
      return str != null && delimiter != null && str.startsWith(delimiter) && str.endsWith(delimiter)
         ? str.substring(delimiter.length(), str.length() - delimiter.length())
         : str;
   }
}
