package net.minecraft.core;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

// $VF: synthetic class
final class GlobalPos$$Lambda implements BiFunction {
   private GlobalPos$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return GlobalPos.of((ResourceKey<Level>)var1, (BlockPos)var2);
   }
}
