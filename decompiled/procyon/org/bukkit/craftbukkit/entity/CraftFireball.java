// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.Projectile;
import org.bukkit.craftbukkit.util.CraftVector;
import org.jetbrains.annotations.NotNull;
import com.google.common.base.Preconditions;
import org.bukkit.util.Vector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Fireball;

public class CraftFireball extends AbstractProjectile implements Fireball
{
    public CraftFireball(final CraftServer server, final AbstractHurtingProjectile entity) {
        super(server, entity);
    }
    
    @Override
    public AbstractHurtingProjectile getHandle() {
        return (AbstractHurtingProjectile)super.entity;
    }
    
    @Override
    public float getYield() {
        return this.getHandle().bukkitYield;
    }
    
    @Override
    public boolean isIncendiary() {
        return this.getHandle().isIncendiary;
    }
    
    @Override
    public void setIsIncendiary(final boolean isIncendiary) {
        this.getHandle().isIncendiary = isIncendiary;
    }
    
    @Override
    public void setYield(final float yield) {
        this.getHandle().bukkitYield = yield;
    }
    
    @Override
    public Vector getDirection() {
        return this.getAcceleration();
    }
    
    @Override
    public void setDirection(Vector direction) {
        Preconditions.checkArgument(direction != null, (Object)"Vector direction cannot be null");
        if (direction.isZero()) {
            this.setVelocity(direction);
            this.setAcceleration(direction);
            return;
        }
        direction = direction.clone().normalize();
        this.setVelocity(direction.clone().multiply(this.getVelocity().length()));
        this.setAcceleration(direction.multiply(this.getAcceleration().length()));
    }
    
    @Override
    public void setAcceleration(@NotNull final Vector acceleration) {
        Preconditions.checkArgument(acceleration != null, (Object)"Vector acceleration cannot be null");
        this.getHandle().assignDirectionalMovement(CraftVector.toVec3(acceleration), acceleration.length());
        this.update();
    }
    
    @NotNull
    @Override
    public Vector getAcceleration() {
        return CraftVector.toBukkit(this.getHandle().getDeltaMovement());
    }
    
    @Override
    public void setPower(final Vector power) {
        this.setAcceleration(power);
    }
    
    @Override
    public Vector getPower() {
        return this.getAcceleration();
    }
}
