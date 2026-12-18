package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.LeashHitch;

public class CraftLeash extends CraftBlockAttachedEntity implements LeashHitch {
   public CraftLeash(CraftServer server, LeashFenceKnotEntity entity) {
      super(server, entity);
   }

   public LeashFenceKnotEntity getHandle() {
      return (LeashFenceKnotEntity)super.entity;
   }

   @Override
   public boolean setFacingDirection(BlockFace face, boolean force) {
      Preconditions.checkArgument(face == BlockFace.SELF, "%s is not a valid facing direction", face);
      return force || this.getHandle().generation || this.getHandle().survives();
   }

   @Override
   public BlockFace getFacing() {
      return BlockFace.SELF;
   }

   @Override
   public BlockFace getAttachedFace() {
      return BlockFace.SELF;
   }

   @Override
   public void setFacingDirection(BlockFace face) {
   }
}
