package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;

// $VF: synthetic class
final class FireworkRocketItem$$Lambda implements ProjectileItem.PositionFunction {
   private FireworkRocketItem$$Lambda() {
   }

   @Override
   public Position getDispensePosition(BlockSource var1, Direction var2) {
      return FireworkRocketItem.getEntityJustOutsideOfBlockPos(var1, var2);
   }
}
