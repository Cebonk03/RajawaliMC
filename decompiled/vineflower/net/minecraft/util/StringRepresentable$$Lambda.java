package net.minecraft.util;

import java.util.function.Function;

// $VF: synthetic class
final class StringRepresentable$$Lambda implements Function {
   private StringRepresentable$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((StringRepresentable)var1).getSerializedName();
   }
}
