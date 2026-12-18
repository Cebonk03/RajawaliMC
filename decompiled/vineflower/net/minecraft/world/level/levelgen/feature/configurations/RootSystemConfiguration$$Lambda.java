package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function13;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

// $VF: synthetic class
final class RootSystemConfiguration$$Lambda implements Function13 {
   private RootSystemConfiguration$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1,
      Object var2,
      Object var3,
      Object var4,
      Object var5,
      Object var6,
      Object var7,
      Object var8,
      Object var9,
      Object var10,
      Object var11,
      Object var12,
      Object var13
   ) {
      return new RootSystemConfiguration(
         (Holder<PlacedFeature>)var1,
         (Integer)var2,
         (Integer)var3,
         (TagKey<Block>)var4,
         (BlockStateProvider)var5,
         (Integer)var6,
         (Integer)var7,
         (Integer)var8,
         (Integer)var9,
         (BlockStateProvider)var10,
         (Integer)var11,
         (Integer)var12,
         (BlockPredicate)var13
      );
   }
}
