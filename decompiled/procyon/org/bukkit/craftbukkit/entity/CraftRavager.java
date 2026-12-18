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
import net.minecraft.world.entity.raid.Raider;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Ravager;

public class CraftRavager extends CraftRaider implements Ravager
{
    public CraftRavager(final CraftServer server, final net.minecraft.world.entity.monster.Ravager entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Ravager getHandle() {
        return (net.minecraft.world.entity.monster.Ravager)super.entity;
    }
    
    @Override
    public int getAttackTicks() {
        return this.getHandle().getAttackTick();
    }
    
    @Override
    public void setAttackTicks(final int ticks) {
        this.getHandle().attackTick = ticks;
    }
    
    @Override
    public int getStunnedTicks() {
        return this.getHandle().getStunnedTick();
    }
    
    @Override
    public void setStunnedTicks(final int ticks) {
        this.getHandle().stunnedTick = ticks;
    }
    
    @Override
    public int getRoarTicks() {
        return this.getHandle().getRoarTick();
    }
    
    @Override
    public void setRoarTicks(final int ticks) {
        this.getHandle().roarTick = ticks;
    }
}
