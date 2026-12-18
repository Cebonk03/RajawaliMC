package net.minecraft.world.level.block.state.properties;

import java.util.function.Supplier;

// $VF: synthetic class
final class Property$$Lambda implements Supplier {
   private final Property arg$1;
   private final String arg$2;

   private Property$$Lambda(Property var1, String var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$new$1(this.arg$2);
   }
}
