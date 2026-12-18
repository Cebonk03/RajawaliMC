package io.sentry.util;

import io.sentry.hints.ApplyScopeData;
import io.sentry.hints.Cached;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class ApplyScopeUtils {
   private ApplyScopeUtils() {
   }

   public static boolean shouldApplyScopeData(@Nullable Object hint) {
      return !(hint instanceof Cached) || hint instanceof ApplyScopeData;
   }
}
