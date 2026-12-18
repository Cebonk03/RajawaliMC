// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Endermite;

public class CraftEndermite extends CraftMonster implements Endermite
{
    public CraftEndermite(final CraftServer server, final net.minecraft.world.entity.monster.Endermite entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Endermite getHandle() {
        return (net.minecraft.world.entity.monster.Endermite)super.entity;
    }
    
    @Override
    public boolean isPlayerSpawned() {
        return false;
    }
    
    @Override
    public void setPlayerSpawned(final boolean playerSpawned) {
    }
    
    @Override
    public void setLifetimeTicks(final int ticks) {
        this.getHandle().life = ticks;
    }
    
    @Override
    public int getLifetimeTicks() {
        return this.getHandle().life;
    }
}
