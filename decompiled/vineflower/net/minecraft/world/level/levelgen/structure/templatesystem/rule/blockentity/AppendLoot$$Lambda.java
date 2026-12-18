package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

// $VF: synthetic class
final class AppendLoot$$Lambda implements Function {
   private AppendLoot$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new AppendLoot((ResourceKey<LootTable>)var1);
   }
}
