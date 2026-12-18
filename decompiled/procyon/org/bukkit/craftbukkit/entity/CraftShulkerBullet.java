// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ShulkerBullet;

public class CraftShulkerBullet extends AbstractProjectile implements ShulkerBullet
{
    public CraftShulkerBullet(final CraftServer server, final net.minecraft.world.entity.projectile.ShulkerBullet entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.ShulkerBullet getHandle() {
        return (net.minecraft.world.entity.projectile.ShulkerBullet)super.entity;
    }
    
    @Override
    public Entity getTarget() {
        return (this.getHandle().getTarget() != null) ? this.getHandle().getTarget().getBukkitEntity() : null;
    }
    
    @Override
    public void setTarget(final Entity target) {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot set target during world generation");
        this.getHandle().setTarget((target == null) ? null : ((CraftEntity)target).getHandle());
    }
    
    @Override
    public Vector getTargetDelta() {
        final net.minecraft.world.entity.projectile.ShulkerBullet bullet = this.getHandle();
        return new Vector(bullet.targetDeltaX, bullet.targetDeltaY, bullet.targetDeltaZ);
    }
    
    @Override
    public void setTargetDelta(final Vector vector) {
        final net.minecraft.world.entity.projectile.ShulkerBullet bullet = this.getHandle();
        bullet.targetDeltaX = vector.getX();
        bullet.targetDeltaY = vector.getY();
        bullet.targetDeltaZ = vector.getZ();
    }
    
    @Override
    public BlockFace getCurrentMovementDirection() {
        final Direction dir = this.getHandle().currentMoveDirection;
        if (dir == null) {
            return null;
        }
        return CraftBlock.notchToBlockFace(dir);
    }
    
    @Override
    public void setCurrentMovementDirection(final BlockFace movementDirection) {
        this.getHandle().currentMoveDirection = CraftBlock.blockFaceToNotch(movementDirection);
    }
    
    @Override
    public int getFlightSteps() {
        return this.getHandle().flightSteps;
    }
    
    @Override
    public void setFlightSteps(final int steps) {
        this.getHandle().flightSteps = steps;
    }
}
