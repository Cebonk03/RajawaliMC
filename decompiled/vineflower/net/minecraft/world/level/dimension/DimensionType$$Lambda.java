package net.minecraft.world.level.dimension;

import com.mojang.datafixers.util.Function14;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.timeline.Timeline;

// $VF: synthetic class
final class DimensionType$$Lambda implements Function14 {
   private DimensionType$$Lambda() {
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
      Object var13,
      Object var14
   ) {
      return new DimensionType(
         (Boolean)var1,
         (Boolean)var2,
         (Boolean)var3,
         (Double)var4,
         (Integer)var5,
         (Integer)var6,
         (Integer)var7,
         (TagKey<Block>)var8,
         (Float)var9,
         (DimensionType.MonsterSettings)var10,
         (DimensionType.Skybox)var11,
         (DimensionType.CardinalLightType)var12,
         (EnvironmentAttributeMap)var13,
         (HolderSet<Timeline>)var14
      );
   }
}
