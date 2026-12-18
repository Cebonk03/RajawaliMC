package net.minecraft.nbt;

import java.util.function.Supplier;

// $VF: synthetic class
final class NbtOps$$Lambda implements Supplier {
   private final Tag arg$1;

   private NbtOps$$Lambda(Tag var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return NbtOps.lambda$mergeToList$8(this.arg$1);
   }
}
