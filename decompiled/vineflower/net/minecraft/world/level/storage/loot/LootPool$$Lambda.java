package net.minecraft.world.level.storage.loot;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class LootPool$$Lambda implements Function5 {
   private LootPool$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new LootPool(
         (List<LootPoolEntryContainer>)var1, (List<LootItemCondition>)var2, (List<LootItemFunction>)var3, (NumberProvider)var4, (NumberProvider)var5
      );
   }
}
