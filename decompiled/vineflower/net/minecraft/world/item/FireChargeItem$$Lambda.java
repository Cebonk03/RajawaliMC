package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;

// $VF: synthetic class
final class FireChargeItem$$Lambda implements ProjectileItem.PositionFunction {
   private FireChargeItem$$Lambda() {
   }

   @Override
   public Position getDispensePosition(BlockSource var1, Direction var2) {
      return FireChargeItem.lambda$createDispenseConfig$0(var1, var2);
   }
}
