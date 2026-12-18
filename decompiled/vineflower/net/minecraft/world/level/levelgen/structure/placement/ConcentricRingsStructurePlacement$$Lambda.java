package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.datafixers.util.Function9;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.biome.Biome;

// $VF: synthetic class
final class ConcentricRingsStructurePlacement$$Lambda implements Function9 {
   private ConcentricRingsStructurePlacement$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9) {
      return new ConcentricRingsStructurePlacement(
         (Vec3i)var1,
         (StructurePlacement.FrequencyReductionMethod)var2,
         (Float)var3,
         (Integer)var4,
         (Optional<StructurePlacement.ExclusionZone>)var5,
         (Integer)var6,
         (Integer)var7,
         (Integer)var8,
         (HolderSet<Biome>)var9
      );
   }
}
