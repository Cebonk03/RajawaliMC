package net.minecraft.world.level.block;

import java.util.function.Function;
import net.minecraft.core.BlockPos;

// $VF: synthetic class
final class EnchantingTableBlock$$Lambda implements Function {
   private EnchantingTableBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((BlockPos)var1).immutable();
   }
}
