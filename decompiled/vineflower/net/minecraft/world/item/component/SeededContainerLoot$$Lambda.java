package net.minecraft.world.item.component;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

// $VF: synthetic class
final class SeededContainerLoot$$Lambda implements BiFunction {
   private SeededContainerLoot$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SeededContainerLoot((ResourceKey<LootTable>)var1, (Long)var2);
   }
}
