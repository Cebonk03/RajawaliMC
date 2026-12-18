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
import org.bukkit.entity.Zoglin;

public class CraftZoglin extends CraftMonster implements Zoglin
{
    public CraftZoglin(final CraftServer server, final net.minecraft.world.entity.monster.Zoglin entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Zoglin getHandle() {
        return (net.minecraft.world.entity.monster.Zoglin)super.entity;
    }
    
    @Override
    public boolean isBaby() {
        return this.getHandle().isBaby();
    }
    
    @Override
    public void setBaby(final boolean flag) {
        this.getHandle().setBaby(flag);
    }
    
    @Override
    public int getAge() {
        return this.getHandle().isBaby() ? -1 : 0;
    }
    
    @Override
    public void setAge(final int i) {
        this.getHandle().setBaby(i < 0);
    }
    
    @Override
    public void setAgeLock(final boolean b) {
    }
    
    @Override
    public boolean getAgeLock() {
        return false;
    }
    
    @Override
    public void setBaby() {
        this.getHandle().setBaby(true);
    }
    
    @Override
    public void setAdult() {
        this.getHandle().setBaby(false);
    }
    
    @Override
    public boolean isAdult() {
        return !this.getHandle().isBaby();
    }
    
    @Override
    public boolean canBreed() {
        return false;
    }
    
    @Override
    public void setBreed(final boolean b) {
    }
}
