// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.Mob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Ghast;

public class CraftGhast extends CraftMob implements Ghast, CraftEnemy
{
    public CraftGhast(final CraftServer server, final net.minecraft.world.entity.monster.Ghast entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Ghast getHandle() {
        return (net.minecraft.world.entity.monster.Ghast)super.entity;
    }
    
    @Override
    public boolean isCharging() {
        return this.getHandle().isCharging();
    }
    
    @Override
    public void setCharging(final boolean flag) {
        this.getHandle().setCharging(flag);
    }
    
    @Override
    public int getExplosionPower() {
        return this.getHandle().getExplosionPower();
    }
    
    @Override
    public void setExplosionPower(final int explosionPower) {
        Preconditions.checkArgument(explosionPower >= 0 && explosionPower <= 127, (Object)"The explosion power has to be between 0 and 127");
        this.getHandle().setExplosionPower(explosionPower);
    }
}
