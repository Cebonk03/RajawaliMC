package net.minecraft.world.item.enchantment;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class ConditionalEffect$$Lambda implements BiFunction {
   private ConditionalEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ConditionalEffect<>(var1, (Optional<LootItemCondition>)var2);
   }
}
