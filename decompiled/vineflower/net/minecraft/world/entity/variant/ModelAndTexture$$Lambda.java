package net.minecraft.world.entity.variant;

import java.util.function.BiFunction;
import net.minecraft.core.ClientAsset;

// $VF: synthetic class
final class ModelAndTexture$$Lambda implements BiFunction {
   private ModelAndTexture$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ModelAndTexture<>(var1, (ClientAsset.ResourceTexture)var2);
   }
}
