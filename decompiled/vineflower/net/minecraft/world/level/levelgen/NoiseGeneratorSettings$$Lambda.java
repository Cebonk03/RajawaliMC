package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function11;
import java.util.List;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class NoiseGeneratorSettings$$Lambda implements Function11 {
   private NoiseGeneratorSettings$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10, Object var11
   ) {
      return new NoiseGeneratorSettings(
         (NoiseSettings)var1,
         (BlockState)var2,
         (BlockState)var3,
         (NoiseRouter)var4,
         (SurfaceRules.RuleSource)var5,
         (List<Climate.ParameterPoint>)var6,
         (Integer)var7,
         (Boolean)var8,
         (Boolean)var9,
         (Boolean)var10,
         (Boolean)var11
      );
   }
}
