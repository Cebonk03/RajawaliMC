package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.core.Direction;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.util.Vector;

public class CraftShulkerBullet extends AbstractProjectile implements ShulkerBullet {
   public CraftShulkerBullet(CraftServer server, net.minecraft.world.entity.projectile.ShulkerBullet entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.projectile.ShulkerBullet getHandle() {
      return (net.minecraft.world.entity.projectile.ShulkerBullet)super.entity;
   }

   @Override
   public Entity getTarget() {
      return this.getHandle().getTarget() != null ? this.getHandle().getTarget().getBukkitEntity() : null;
   }

   @Override
   public void setTarget(Entity target) {
      Preconditions.checkState(!this.getHandle().generation, "Cannot set target during world generation");
      this.getHandle().setTarget(target == null ? null : ((CraftEntity)target).getHandle());
   }

   @Override
   public Vector getTargetDelta() {
      net.minecraft.world.entity.projectile.ShulkerBullet bullet = this.getHandle();
      return new Vector(bullet.targetDeltaX, bullet.targetDeltaY, bullet.targetDeltaZ);
   }

   @Override
   public void setTargetDelta(Vector vector) {
      net.minecraft.world.entity.projectile.ShulkerBullet bullet = this.getHandle();
      bullet.targetDeltaX = vector.getX();
      bullet.targetDeltaY = vector.getY();
      bullet.targetDeltaZ = vector.getZ();
   }

   @Override
   public BlockFace getCurrentMovementDirection() {
      Direction dir = this.getHandle().currentMoveDirection;
      return dir == null ? null : CraftBlock.notchToBlockFace(dir);
   }

   @Override
   public void setCurrentMovementDirection(BlockFace movementDirection) {
      this.getHandle().currentMoveDirection = CraftBlock.blockFaceToNotch(movementDirection);
   }

   @Override
   public int getFlightSteps() {
      return this.getHandle().flightSteps;
   }

   @Override
   public void setFlightSteps(int steps) {
      this.getHandle().flightSteps = steps;
   }
}
