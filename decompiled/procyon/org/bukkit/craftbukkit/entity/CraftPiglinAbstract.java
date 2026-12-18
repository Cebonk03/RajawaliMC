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
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.PiglinAbstract;

public class CraftPiglinAbstract extends CraftMonster implements PiglinAbstract
{
    public CraftPiglinAbstract(final CraftServer server, final AbstractPiglin entity) {
        super(server, entity);
    }
    
    @Override
    public AbstractPiglin getHandle() {
        return (AbstractPiglin)super.entity;
    }
    
    @Override
    public boolean isImmuneToZombification() {
        return this.getHandle().isImmuneToZombification();
    }
    
    @Override
    public void setImmuneToZombification(final boolean flag) {
        this.getHandle().setImmuneToZombification(flag);
    }
    
    @Override
    public int getConversionTime() {
        Preconditions.checkState(this.isConverting(), (Object)"Entity not converting");
        return this.getHandle().timeInOverworld;
    }
    
    @Override
    public void setConversionTime(final int time) {
        if (time < 0) {
            this.getHandle().timeInOverworld = -1;
            this.getHandle().setImmuneToZombification(false);
        }
        else {
            this.getHandle().timeInOverworld = time;
        }
    }
    
    @Override
    public boolean isConverting() {
        return this.getHandle().isConverting();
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
