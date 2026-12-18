package net.minecraft.core.component;

import java.util.function.Supplier;

// $VF: synthetic class
final class DataComponentType$Builder$$Lambda implements Supplier {
   private final DataComponentType.Builder arg$1;

   private DataComponentType$Builder$$Lambda(DataComponentType.Builder var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$build$0();
   }
}
