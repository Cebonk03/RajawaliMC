package gg.hoplite;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.world.level.levelgen.DensityFunction;

// $VF: synthetic class
final class HopliteWorldGenerationFunctions$Stretch$$Lambda implements Function3 {
   private HopliteWorldGenerationFunctions$Stretch$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new HopliteWorldGenerationFunctions.Stretch((DensityFunction)var1, (Optional<Double>)var2, (Optional<Double>)var3);
   }
}
