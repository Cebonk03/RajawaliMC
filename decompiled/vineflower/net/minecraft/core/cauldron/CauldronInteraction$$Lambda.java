package net.minecraft.core.cauldron;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class CauldronInteraction$$Lambda implements CauldronInteraction {
   private CauldronInteraction$$Lambda() {
   }

   @Override
   public InteractionResult interact(BlockState var1, Level var2, BlockPos var3, Player var4, InteractionHand var5, ItemStack var6, Direction var7) {
      return CauldronInteraction.lambda$bootStrap$9(var1, var2, var3, var4, var5, var6, var7);
   }
}
