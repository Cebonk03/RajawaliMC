package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

// $VF: synthetic class
final class LootItemFunctions$$Lambda implements BiFunction {
   private final List arg$1;

   private LootItemFunctions$$Lambda(List var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return LootItemFunctions.lambda$compose$3(this.arg$1, (ItemStack)var1, (LootContext)var2);
   }
}
