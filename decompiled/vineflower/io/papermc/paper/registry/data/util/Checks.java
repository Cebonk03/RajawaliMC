package io.papermc.paper.registry.data.util;

import java.util.OptionalInt;
import org.jspecify.annotations.Nullable;

public final class Checks {
   public static <T> T asConfigured(@Nullable T value, String field) {
      if (value == null) {
         throw new IllegalStateException(field + " has not been configured");
      } else {
         return value;
      }
   }

   public static int asConfigured(OptionalInt value, String field) {
      if (value.isEmpty()) {
         throw new IllegalStateException(field + " has not been configured");
      } else {
         return value.getAsInt();
      }
   }

   public static <T> T asArgument(@Nullable T value, String field) {
      if (value == null) {
         throw new IllegalArgumentException("argument " + field + " cannot be null");
      } else {
         return value;
      }
   }

   public static int asArgumentRange(int value, String field, int min, int max) {
      if (value >= min && value <= max) {
         return value;
      } else {
         throw new IllegalArgumentException("argument " + field + " must be [" + min + ", " + max + "]");
      }
   }

   public static int asArgumentMin(int value, String field, int min) {
      if (value < min) {
         throw new IllegalArgumentException("argument " + field + " must be [" + min + ",+inf)");
      } else {
         return value;
      }
   }

   public static float asArgumentMinExclusive(float value, String field, float min) {
      if (value <= min) {
         throw new IllegalArgumentException("argument " + field + " must be (" + min + ",+inf)");
      } else {
         return value;
      }
   }

   private Checks() {
   }
}
