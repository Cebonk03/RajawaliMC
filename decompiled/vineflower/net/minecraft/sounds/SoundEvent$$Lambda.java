package net.minecraft.sounds;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class SoundEvent$$Lambda implements BiFunction {
   private SoundEvent$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return SoundEvent.create((Identifier)var1, (Optional<Float>)var2);
   }
}
