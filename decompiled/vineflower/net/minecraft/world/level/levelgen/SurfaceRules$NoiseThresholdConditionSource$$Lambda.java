package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function3;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

// $VF: synthetic class
final class SurfaceRules$NoiseThresholdConditionSource$$Lambda implements Function3 {
   private SurfaceRules$NoiseThresholdConditionSource$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SurfaceRules.NoiseThresholdConditionSource((ResourceKey<NormalNoise.NoiseParameters>)var1, (Double)var2, (Double)var3);
   }
}
