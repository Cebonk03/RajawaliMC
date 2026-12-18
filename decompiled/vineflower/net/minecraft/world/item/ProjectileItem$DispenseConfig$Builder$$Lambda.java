package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;

// $VF: synthetic class
final class ProjectileItem$DispenseConfig$Builder$$Lambda implements ProjectileItem.PositionFunction {
   private ProjectileItem$DispenseConfig$Builder$$Lambda() {
   }

   @Override
   public Position getDispensePosition(BlockSource var1, Direction var2) {
      return ProjectileItem.DispenseConfig.Builder.lambda$new$0(var1, var2);
   }
}
