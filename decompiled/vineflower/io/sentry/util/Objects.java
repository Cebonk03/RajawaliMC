package io.sentry.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class Objects {
   private Objects() {
   }

   public static <T> T requireNonNull(@Nullable T obj, @NotNull String message) {
      if (obj == null) {
         throw new IllegalArgumentException(message);
      } else {
         return obj;
      }
   }
}
