package net.minecraft.nbt;

import java.util.function.Consumer;

// $VF: synthetic class
final class CompoundTag$$Lambda implements Consumer {
   private final String arg$1;
   private final Tag arg$2;

   private CompoundTag$$Lambda(String var1, Tag var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      CompoundTag.lambda$read$3(this.arg$1, this.arg$2, (String)var1);
   }
}
