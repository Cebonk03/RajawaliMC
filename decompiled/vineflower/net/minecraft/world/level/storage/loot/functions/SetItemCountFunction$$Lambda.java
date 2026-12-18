package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class SetItemCountFunction$$Lambda implements Function3 {
   private SetItemCountFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SetItemCountFunction((List<LootItemCondition>)var1, (NumberProvider)var2, (Boolean)var3);
   }
}
