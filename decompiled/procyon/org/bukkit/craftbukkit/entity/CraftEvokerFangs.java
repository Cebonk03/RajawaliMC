// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import org.bukkit.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EvokerFangs;

public class CraftEvokerFangs extends CraftEntity implements EvokerFangs
{
    public CraftEvokerFangs(final CraftServer server, final net.minecraft.world.entity.projectile.EvokerFangs entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.EvokerFangs getHandle() {
        return (net.minecraft.world.entity.projectile.EvokerFangs)super.entity;
    }
    
    @Override
    public LivingEntity getOwner() {
        final net.minecraft.world.entity.LivingEntity owner = this.getHandle().getOwner();
        return (owner == null) ? null : ((LivingEntity)owner.getBukkitEntity());
    }
    
    @Override
    public void setOwner(final LivingEntity owner) {
        this.getHandle().setOwner((owner == null) ? null : ((CraftLivingEntity)owner).getHandle());
    }
    
    @Override
    public int getAttackDelay() {
        return this.getHandle().warmupDelayTicks;
    }
    
    @Override
    public void setAttackDelay(final int delay) {
        Preconditions.checkArgument(delay >= 0, (Object)"Delay must be positive");
        this.getHandle().warmupDelayTicks = delay;
    }
}
