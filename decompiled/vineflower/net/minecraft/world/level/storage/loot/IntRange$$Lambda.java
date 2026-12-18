package net.minecraft.world.level.storage.loot;

import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class IntRange$$Lambda implements IntRange.IntChecker {
   private final NumberProvider arg$1;
   private final NumberProvider arg$2;

   private IntRange$$Lambda(NumberProvider var1, NumberProvider var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public boolean test(LootContext var1, int var2) {
      return IntRange.lambda$new$12(this.arg$1, this.arg$2, var1, var2);
   }
}
