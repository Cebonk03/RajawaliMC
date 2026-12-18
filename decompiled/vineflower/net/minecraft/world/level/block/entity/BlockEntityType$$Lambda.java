package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class BlockEntityType$$Lambda implements BlockEntityType.BlockEntitySupplier {
   private BlockEntityType$$Lambda() {
   }

   @Override
   public BlockEntity create(BlockPos var1, BlockState var2) {
      return new CopperGolemStatueBlockEntity(var1, var2);
   }
}
