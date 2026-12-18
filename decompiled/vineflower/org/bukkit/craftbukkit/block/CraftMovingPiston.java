package org.bukkit.craftbukkit.block;

import io.papermc.paper.block.MovingPiston;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

public class CraftMovingPiston extends CraftBlockEntityState<PistonMovingBlockEntity> implements MovingPiston {
   public CraftMovingPiston(World world, PistonMovingBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftMovingPiston(CraftMovingPiston state, Location location) {
      super(state, location);
   }

   public CraftMovingPiston copy() {
      return new CraftMovingPiston(this, null);
   }

   public CraftMovingPiston copy(Location location) {
      return new CraftMovingPiston(this, location);
   }

   @Override
   public BlockData getMovingBlock() {
      return CraftBlockData.fromData(this.getBlockEntity().getMovedState());
   }

   @Override
   public BlockFace getDirection() {
      return CraftBlock.notchToBlockFace(this.getBlockEntity().getDirection());
   }

   @Override
   public boolean isExtending() {
      return this.getBlockEntity().isExtending();
   }

   @Override
   public boolean isPistonHead() {
      return this.getBlockEntity().isSourcePiston();
   }
}
