package net.minecraft.world.level.storage.loot.parameters;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class LootContextParamSets$$Lambda implements Supplier {
   private final Identifier arg$1;

   private LootContextParamSets$$Lambda(Identifier var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return LootContextParamSets.lambda$static$1(this.arg$1);
   }
}
