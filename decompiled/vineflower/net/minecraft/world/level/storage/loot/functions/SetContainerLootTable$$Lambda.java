package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetContainerLootTable$$Lambda implements Function4 {
   private SetContainerLootTable$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new SetContainerLootTable((List<LootItemCondition>)var1, (ResourceKey<LootTable>)var2, (Long)var3, (Holder<BlockEntityType<?>>)var4);
   }
}
