package net.minecraft.util;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class KeyframeTrack$$Lambda implements ToIntFunction {
   private KeyframeTrack$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((Keyframe)var1).ticks();
   }
}
