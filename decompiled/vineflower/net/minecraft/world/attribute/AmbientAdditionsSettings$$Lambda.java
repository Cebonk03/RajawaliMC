package net.minecraft.world.attribute;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class AmbientAdditionsSettings$$Lambda implements BiFunction {
   private AmbientAdditionsSettings$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new AmbientAdditionsSettings((Holder<SoundEvent>)var1, (Double)var2);
   }
}
