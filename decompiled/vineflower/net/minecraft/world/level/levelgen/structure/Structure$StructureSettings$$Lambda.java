package net.minecraft.world.level.levelgen.structure;

import com.mojang.datafixers.util.Function4;
import java.util.Map;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;

// $VF: synthetic class
final class Structure$StructureSettings$$Lambda implements Function4 {
   private Structure$StructureSettings$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new Structure.StructureSettings(
         (HolderSet<Biome>)var1, (Map<MobCategory, StructureSpawnOverride>)var2, (GenerationStep.Decoration)var3, (TerrainAdjustment)var4
      );
   }
}
