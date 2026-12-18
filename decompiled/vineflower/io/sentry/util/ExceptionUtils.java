package io.sentry.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class ExceptionUtils {
   @NotNull
   public static Throwable findRootCause(@NotNull Throwable throwable) {
      Objects.requireNonNull(throwable, "throwable cannot be null");
      Throwable rootCause = throwable;

      while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
         rootCause = rootCause.getCause();
      }

      return rootCause;
   }
}
