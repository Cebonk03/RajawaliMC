package net.minecraft.world.level.block;

import java.util.function.ToIntFunction;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class GlowLichenBlock$$Lambda implements ToIntFunction {
   private final int arg$1;

   private GlowLichenBlock$$Lambda(int var1) {
      this.arg$1 = var1;
   }

   @Override
   public int applyAsInt(Object var1) {
      return GlowLichenBlock.lambda$emission$0(this.arg$1, (BlockState)var1);
   }
}
