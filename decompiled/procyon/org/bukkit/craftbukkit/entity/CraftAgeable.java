// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Ageable;

public class CraftAgeable extends CraftCreature implements Ageable
{
    public CraftAgeable(final CraftServer server, final AgeableMob entity) {
        super(server, entity);
    }
    
    @Override
    public AgeableMob getHandle() {
        return (AgeableMob)super.entity;
    }
    
    @Override
    public int getAge() {
        return this.getHandle().getAge();
    }
    
    @Override
    public void setAge(final int age) {
        this.getHandle().setAge(age);
    }
    
    @Override
    public void setAgeLock(final boolean lock) {
        this.getHandle().ageLocked = lock;
    }
    
    @Override
    public boolean getAgeLock() {
        return this.getHandle().ageLocked;
    }
    
    @Override
    public void setBaby() {
        if (this.isAdult()) {
            this.setAge(-24000);
        }
    }
    
    @Override
    public void setAdult() {
        if (!this.isAdult()) {
            this.setAge(0);
        }
    }
    
    @Override
    public boolean isAdult() {
        return this.getAge() >= 0;
    }
    
    @Override
    public boolean canBreed() {
        return this.getAge() == 0;
    }
    
    @Override
    public void setBreed(final boolean breed) {
        if (breed) {
            this.setAge(0);
        }
        else if (this.isAdult()) {
            this.setAge(6000);
        }
    }
}
