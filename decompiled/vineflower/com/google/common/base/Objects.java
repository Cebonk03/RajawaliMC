package com.google.common.base;

import com.google.common.annotations.GwtCompatible;
import org.jspecify.annotations.Nullable;

@GwtCompatible
public final class Objects extends ExtraObjectsMethodsForWeb {
   public static boolean equal(@Nullable Object a, @Nullable Object b) {
      return java.util.Objects.equals(a, b);
   }

   public static int hashCode(@Nullable Object @Nullable ... objects) {
      return java.util.Objects.hash(objects);
   }

   private Objects() {
   }
}
