package org.bukkit.craftbukkit;

import net.minecraft.world.level.ClipContext;
import org.bukkit.FluidCollisionMode;

public final class CraftFluidCollisionMode {
   private CraftFluidCollisionMode() {
   }

   public static ClipContext.Fluid toFluid(FluidCollisionMode fluidCollisionMode) {
      if (fluidCollisionMode == null) {
         return null;
      }

      return switch (fluidCollisionMode) {
         case ALWAYS -> ClipContext.Fluid.ANY;
         case SOURCE_ONLY -> ClipContext.Fluid.SOURCE_ONLY;
         case NEVER -> ClipContext.Fluid.NONE;
      };
   }
}
