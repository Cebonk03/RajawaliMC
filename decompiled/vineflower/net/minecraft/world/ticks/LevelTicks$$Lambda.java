package net.minecraft.world.ticks;

import java.util.function.BiConsumer;

// $VF: synthetic class
final class LevelTicks$$Lambda implements BiConsumer {
   private final LevelTicks arg$1;

   private LevelTicks$$Lambda(LevelTicks var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      this.arg$1.lambda$new$2((LevelChunkTicks)var1, (ScheduledTick)var2);
   }
}
