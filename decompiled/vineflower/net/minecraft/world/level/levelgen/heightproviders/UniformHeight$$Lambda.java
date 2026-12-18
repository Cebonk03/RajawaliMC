package net.minecraft.world.level.levelgen.heightproviders;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.VerticalAnchor;

// $VF: synthetic class
final class UniformHeight$$Lambda implements BiFunction {
   private UniformHeight$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new UniformHeight((VerticalAnchor)var1, (VerticalAnchor)var2);
   }
}
