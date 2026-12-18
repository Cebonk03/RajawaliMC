// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.Optionull;
import net.minecraft.world.entity.EntityReference;
import java.util.UUID;
import org.bukkit.projectiles.ProjectileSource;
import net.minecraft.world.phys.Vec3;
import org.bukkit.util.Vector;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Projectile;

public abstract class AbstractProjectile extends CraftEntity implements Projectile
{
    public AbstractProjectile(final CraftServer server, final net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.Projectile getHandle() {
        return (net.minecraft.world.entity.projectile.Projectile)super.entity;
    }
    
    @Override
    public boolean doesBounce() {
        return false;
    }
    
    @Override
    public void setBounce(final boolean doesBounce) {
    }
    
    @Override
    public boolean hasLeftShooter() {
        return this.getHandle().leftOwner;
    }
    
    @Override
    public void setHasLeftShooter(final boolean leftShooter) {
        this.getHandle().leftOwner = leftShooter;
    }
    
    @Override
    public boolean hasBeenShot() {
        return this.getHandle().hasBeenShot;
    }
    
    @Override
    public void setHasBeenShot(final boolean beenShot) {
        this.getHandle().hasBeenShot = beenShot;
    }
    
    @Override
    public boolean canHitEntity(final Entity entity) {
        return this.getHandle().canHitEntityPublic(((CraftEntity)entity).getHandle());
    }
    
    @Override
    public void hitEntity(final Entity entity) {
        this.getHandle().preHitTargetOrDeflectSelf(new EntityHitResult(((CraftEntity)entity).getHandle()));
    }
    
    @Override
    public void hitEntity(final Entity entity, final Vector vector) {
        this.getHandle().preHitTargetOrDeflectSelf(new EntityHitResult(((CraftEntity)entity).getHandle(), new Vec3(vector.getX(), vector.getY(), vector.getZ())));
    }
    
    @Override
    public final ProjectileSource getShooter() {
        this.getHandle().refreshProjectileSource(true);
        return this.getHandle().projectileSource;
    }
    
    @Override
    public final void setShooter(final ProjectileSource shooter) {
        if (shooter instanceof final CraftEntity craftEntity) {
            this.getHandle().setOwner(craftEntity.getHandle());
        }
        else {
            this.getHandle().setOwner((net.minecraft.world.entity.Entity)null);
        }
        this.getHandle().projectileSource = shooter;
    }
    
    @Override
    public UUID getOwnerUniqueId() {
        return Optionull.map(this.getHandle().owner, EntityReference::getUUID);
    }
}
