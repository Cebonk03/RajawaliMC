// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.EntityReference;
import org.bukkit.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Vex;

public class CraftVex extends CraftMonster implements Vex
{
    public CraftVex(final CraftServer server, final net.minecraft.world.entity.monster.Vex entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Vex getHandle() {
        return (net.minecraft.world.entity.monster.Vex)super.entity;
    }
    
    @Override
    public Mob getSummoner() {
        final net.minecraft.world.entity.Mob owner = this.getHandle().getOwner();
        return (owner != null) ? ((Mob)owner.getBukkitEntity()) : null;
    }
    
    @Override
    public void setSummoner(final Mob summoner) {
        this.getHandle().owner = ((summoner == null) ? null : EntityReference.of(((CraftMob)summoner).getHandle()));
    }
    
    @Override
    public boolean hasLimitedLifetime() {
        return this.getHandle().hasLimitedLife;
    }
    
    @Override
    public void setLimitedLifetime(final boolean hasLimitedLifetime) {
        this.getHandle().hasLimitedLife = hasLimitedLifetime;
    }
    
    @Override
    public int getLimitedLifetimeTicks() {
        return this.getHandle().limitedLifeTicks;
    }
    
    @Override
    public void setLimitedLifetimeTicks(final int ticks) {
        this.getHandle().limitedLifeTicks = ticks;
    }
    
    @Override
    public boolean isCharging() {
        return this.getHandle().isCharging();
    }
    
    @Override
    public void setCharging(final boolean charging) {
        this.getHandle().setIsCharging(charging);
    }
    
    @Override
    public Location getBound() {
        final BlockPos pos = this.getHandle().getBoundOrigin();
        return (pos == null) ? null : CraftLocation.toBukkit(pos, this.getWorld());
    }
    
    @Override
    public void setBound(final Location location) {
        if (location == null) {
            this.getHandle().setBoundOrigin(null);
        }
        else {
            Preconditions.checkArgument(this.getWorld().equals(location.getWorld()), (Object)"The bound world cannot be different to the entity's world.");
            this.getHandle().setBoundOrigin(CraftLocation.toBlockPosition(location));
        }
    }
    
    @Override
    public int getLifeTicks() {
        return this.getHandle().limitedLifeTicks;
    }
    
    @Override
    public void setLifeTicks(final int lifeTicks) {
        this.getHandle().setLimitedLife(lifeTicks);
        if (lifeTicks < 0) {
            this.getHandle().hasLimitedLife = false;
        }
    }
    
    @Override
    public boolean hasLimitedLife() {
        return this.getHandle().hasLimitedLife;
    }
}
