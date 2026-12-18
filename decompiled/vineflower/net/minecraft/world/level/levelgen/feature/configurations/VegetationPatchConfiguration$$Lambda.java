package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function10;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

// $VF: synthetic class
final class VegetationPatchConfiguration$$Lambda implements Function10 {
   private VegetationPatchConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10) {
      return new VegetationPatchConfiguration(
         (TagKey<Block>)var1,
         (BlockStateProvider)var2,
         (Holder<PlacedFeature>)var3,
         (CaveSurface)var4,
         (IntProvider)var5,
         (Float)var6,
         (Integer)var7,
         (Float)var8,
         (IntProvider)var9,
         (Float)var10
      );
   }
}
