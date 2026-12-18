package net.minecraft.world.level.levelgen.synth;

import com.mojang.datafixers.util.Function5;

// $VF: synthetic class
final class BlendedNoise$$Lambda implements Function5 {
   private BlendedNoise$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return BlendedNoise.createUnseeded((Double)var1, (Double)var2, (Double)var3, (Double)var4, (Double)var5);
   }
}
