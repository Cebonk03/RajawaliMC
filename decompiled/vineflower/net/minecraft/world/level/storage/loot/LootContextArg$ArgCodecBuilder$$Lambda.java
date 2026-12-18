package net.minecraft.world.level.storage.loot;

import java.util.function.Function;

// $VF: synthetic class
final class LootContextArg$ArgCodecBuilder$$Lambda implements Function {
   private final Function arg$1;

   private LootContextArg$ArgCodecBuilder$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return LootContextArg.ArgCodecBuilder.lambda$anyItemStack$3(this.arg$1, (LootContext.ItemStackTarget)var1);
   }
}
