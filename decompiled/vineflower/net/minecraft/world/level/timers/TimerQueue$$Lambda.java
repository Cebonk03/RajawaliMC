package net.minecraft.world.level.timers;

import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

// $VF: synthetic class
final class TimerQueue$$Lambda implements Consumer {
   private final ListTag arg$1;

   private TimerQueue$$Lambda(ListTag var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.add((CompoundTag)var1);
   }
}
