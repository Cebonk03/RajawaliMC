package net.minecraft.world.level.timers;

import java.util.function.Function;

// $VF: synthetic class
final class TimerCallbacks$$Lambda implements Function {
   private TimerCallbacks$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((TimerCallback)var1).codec();
   }
}
