package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function9;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;

// $VF: synthetic class
final class LocationPredicate$$Lambda implements Function9 {
   private LocationPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9) {
      return new LocationPredicate(
         (Optional<LocationPredicate.PositionPredicate>)var1,
         (Optional<HolderSet<Biome>>)var2,
         (Optional<HolderSet<Structure>>)var3,
         (Optional<ResourceKey<Level>>)var4,
         (Optional<Boolean>)var5,
         (Optional<LightPredicate>)var6,
         (Optional<BlockPredicate>)var7,
         (Optional<FluidPredicate>)var8,
         (Optional<Boolean>)var9
      );
   }
}
