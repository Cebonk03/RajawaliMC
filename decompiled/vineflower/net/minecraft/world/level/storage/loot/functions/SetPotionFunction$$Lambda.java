package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetPotionFunction$$Lambda implements BiFunction {
   private SetPotionFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SetPotionFunction((List<LootItemCondition>)var1, (Holder<Potion>)var2);
   }
}
