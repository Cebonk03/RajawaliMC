package io.sentry.protocol;

import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class MeasurementValue {
   private final float value;

   public MeasurementValue(float value) {
      this.value = value;
   }

   @TestOnly
   public float getValue() {
      return this.value;
   }
}
