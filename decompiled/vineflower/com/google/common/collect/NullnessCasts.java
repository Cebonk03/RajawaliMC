package com.google.common.collect;

import com.google.common.annotations.GwtCompatible;
import org.jspecify.annotations.Nullable;

@GwtCompatible
final class NullnessCasts {
   @ParametricNullness
   static <T> T uncheckedCastNullableTToT(@Nullable T t) {
      return t;
   }

   @ParametricNullness
   static <T> T unsafeNull() {
      return null;
   }

   private NullnessCasts() {
   }
}
