package org.bukkit.craftbukkit.entity;

import net.minecraft.core.BlockPos;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.Bat;

public class CraftBat extends CraftAmbient implements Bat {
   public CraftBat(CraftServer server, net.minecraft.world.entity.ambient.Bat entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.ambient.Bat getHandle() {
      return (net.minecraft.world.entity.ambient.Bat)super.entity;
   }

   @Override
   public boolean isAwake() {
      return !this.getHandle().isResting();
   }

   @Override
   public void setAwake(boolean state) {
      this.getHandle().setResting(!state);
   }

   @Override
   public Location getTargetLocation() {
      BlockPos pos = this.getHandle().targetPosition;
      return pos == null ? null : CraftLocation.toBukkit(pos, this.getHandle().level());
   }

   @Override
   public void setTargetLocation(Location location) {
      BlockPos pos = null;
      if (location != null) {
         pos = CraftLocation.toBlockPosition(location);
      }

      this.getHandle().targetPosition = pos;
   }
}
