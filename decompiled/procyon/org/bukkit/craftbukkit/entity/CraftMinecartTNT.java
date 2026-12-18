// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import com.google.common.base.Preconditions;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.minecart.ExplosiveMinecart;

public class CraftMinecartTNT extends CraftMinecart implements ExplosiveMinecart
{
    public CraftMinecartTNT(final CraftServer server, final MinecartTNT entity) {
        super(server, entity);
    }
    
    @Override
    public MinecartTNT getHandle() {
        return (MinecartTNT)super.entity;
    }
    
    @Override
    public float getYield() {
        return this.getHandle().explosionPowerBase;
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
        this.getHandle().explosionPowerBase = yield;
    }
    
    @Override
    public float getExplosionSpeedFactor() {
        return this.getHandle().explosionSpeedFactor;
    }
    
    @Override
    public void setExplosionSpeedFactor(final float factor) {
        this.getHandle().explosionSpeedFactor = factor;
    }
    
    @Override
    public void setFuseTicks(final int ticks) {
        this.getHandle().fuse = ticks;
    }
    
    @Override
    public int getFuseTicks() {
        return this.getHandle().getFuse();
    }
    
    @Override
    public void ignite() {
        this.getHandle().primeFuse(null);
    }
    
    @Override
    public boolean isIgnited() {
        return this.getHandle().isPrimed();
    }
    
    @Override
    public void explode() {
        this.getHandle().explode(null, this.getHandle().getDeltaMovement().horizontalDistanceSqr());
    }
    
    @Override
    public void explode(final double power) {
        Preconditions.checkArgument(0.0 <= power && power <= Mth.square(5), "Power must be in range [0, 25] (got %s)", (Object)power);
        this.getHandle().explode(null, power);
    }
}
