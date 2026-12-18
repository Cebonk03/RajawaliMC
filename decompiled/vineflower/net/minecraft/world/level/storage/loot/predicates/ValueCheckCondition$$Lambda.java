package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class ValueCheckCondition$$Lambda implements BiFunction {
   private ValueCheckCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ValueCheckCondition((NumberProvider)var1, (IntRange)var2);
   }
}
