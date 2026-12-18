package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetInstrumentFunction$$Lambda implements BiFunction {
   private SetInstrumentFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SetInstrumentFunction((List<LootItemCondition>)var1, (TagKey<Instrument>)var2);
   }
}
