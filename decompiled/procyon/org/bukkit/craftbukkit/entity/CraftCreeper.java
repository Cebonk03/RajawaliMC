// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import org.bukkit.entity.Entity;
import com.google.common.base.Preconditions;
import org.bukkit.event.Event;
import org.bukkit.event.entity.CreeperPowerEvent;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Creeper;

public class CraftCreeper extends CraftMonster implements Creeper
{
    public CraftCreeper(final CraftServer server, final net.minecraft.world.entity.monster.Creeper entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Creeper getHandle() {
        return (net.minecraft.world.entity.monster.Creeper)super.entity;
    }
    
    @Override
    public boolean isPowered() {
        return this.getHandle().isPowered();
    }
    
    @Override
    public void setPowered(final boolean powered) {
        final CreeperPowerEvent.PowerCause cause = powered ? CreeperPowerEvent.PowerCause.SET_ON : CreeperPowerEvent.PowerCause.SET_OFF;
        if (this.getHandle().generation || !this.callPowerEvent(cause)) {
            this.getHandle().setPowered(powered);
        }
    }
    
    private boolean callPowerEvent(final CreeperPowerEvent.PowerCause cause) {
        final CreeperPowerEvent event = new CreeperPowerEvent((Creeper)this.getHandle().getBukkitEntity(), cause);
        super.server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }
    
    @Override
    public void setMaxFuseTicks(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks < 0");
        this.getHandle().maxSwell = ticks;
    }
    
    @Override
    public int getMaxFuseTicks() {
        return this.getHandle().maxSwell;
    }
    
    @Override
    public void setFuseTicks(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks < 0");
        Preconditions.checkArgument(ticks <= this.getMaxFuseTicks(), (Object)"ticks > maxFuseTicks");
        this.getHandle().swell = ticks;
    }
    
    @Override
    public int getFuseTicks() {
        return this.getHandle().swell;
    }
    
    @Override
    public void setExplosionRadius(final int radius) {
        Preconditions.checkArgument(radius >= 0, (Object)"radius < 0");
        this.getHandle().explosionRadius = radius;
    }
    
    @Override
    public int getExplosionRadius() {
        return this.getHandle().explosionRadius;
    }
    
    @Override
    public void explode() {
        this.getHandle().explodeCreeper();
    }
    
    @Override
    public void ignite(final Entity entity) {
        Preconditions.checkNotNull(entity, (Object)"entity cannot be null");
        this.getHandle().entityIgniter = ((CraftEntity)entity).getHandle();
        this.getHandle().ignite();
    }
    
    @Override
    public void ignite() {
        this.getHandle().ignite();
    }
    
    @Override
    public Entity getIgniter() {
        return (this.getHandle().entityIgniter != null) ? this.getHandle().entityIgniter.getBukkitEntity() : null;
    }
    
    @Override
    public void setIgnited(final boolean ignited) {
        this.getHandle().setIgnited(ignited);
    }
    
    @Override
    public boolean isIgnited() {
        return this.getHandle().isIgnited();
    }
}
