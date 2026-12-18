package net.minecraft.world.level.storage.loot.functions;

import java.util.function.Function;

// $VF: synthetic class
final class ListOperation$$Lambda implements Function {
   private final int arg$1;

   private ListOperation$$Lambda(int var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return ListOperation.lambda$codec$2(this.arg$1, (ListOperation)var1);
   }
}
