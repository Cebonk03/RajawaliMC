package net.minecraft.world.level.block.entity.trialspawner;

import com.mojang.datafixers.util.Function9;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.storage.loot.LootTable;

// $VF: synthetic class
final class TrialSpawnerConfig$$Lambda implements Function9 {
   private TrialSpawnerConfig$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9) {
      return new TrialSpawnerConfig(
         (Integer)var1,
         (Float)var2,
         (Float)var3,
         (Float)var4,
         (Float)var5,
         (Integer)var6,
         (WeightedList<SpawnData>)var7,
         (WeightedList<ResourceKey<LootTable>>)var8,
         (ResourceKey<LootTable>)var9
      );
   }
}
