package net.minecraft.world.level.storage.loot.entries;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class CompositeEntryBase$$Lambda implements BiFunction {
   private final CompositeEntryBase.CompositeEntryConstructor arg$1;

   private CompositeEntryBase$$Lambda(CompositeEntryBase.CompositeEntryConstructor var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return this.arg$1.create((List<LootPoolEntryContainer>)var1, (List<LootItemCondition>)var2);
   }
}
