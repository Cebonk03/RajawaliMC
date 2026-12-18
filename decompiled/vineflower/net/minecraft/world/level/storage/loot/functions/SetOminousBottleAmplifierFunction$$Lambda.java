package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class SetOminousBottleAmplifierFunction$$Lambda implements BiFunction {
   private SetOminousBottleAmplifierFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SetOminousBottleAmplifierFunction((List<LootItemCondition>)var1, (NumberProvider)var2);
   }
}
