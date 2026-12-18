package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;

// $VF: synthetic class
final class WindChargeItem$$Lambda implements ProjectileItem.PositionFunction {
   private WindChargeItem$$Lambda() {
   }

   @Override
   public Position getDispensePosition(BlockSource var1, Direction var2) {
      return WindChargeItem.lambda$createDispenseConfig$1(var1, var2);
   }
}
