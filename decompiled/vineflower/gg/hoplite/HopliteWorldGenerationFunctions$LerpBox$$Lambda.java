package gg.hoplite;

import com.mojang.datafixers.util.Function7;
import net.minecraft.world.level.levelgen.DensityFunction;

// $VF: synthetic class
final class HopliteWorldGenerationFunctions$LerpBox$$Lambda implements Function7 {
   private HopliteWorldGenerationFunctions$LerpBox$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new HopliteWorldGenerationFunctions.LerpBox(
         (DensityFunction)var1, (DensityFunction)var2, (Integer)var3, (Integer)var4, (Integer)var5, (Integer)var6, (Integer)var7
      );
   }
}
