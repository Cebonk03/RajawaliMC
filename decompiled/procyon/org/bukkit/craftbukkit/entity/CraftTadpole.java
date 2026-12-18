// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Tadpole;

public class CraftTadpole extends CraftFish implements Tadpole
{
    public CraftTadpole(final CraftServer server, final net.minecraft.world.entity.animal.frog.Tadpole entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.frog.Tadpole getHandle() {
        return (net.minecraft.world.entity.animal.frog.Tadpole)super.entity;
    }
    
    @Override
    public int getAge() {
        return this.getHandle().age;
    }
    
    @Override
    public void setAge(final int age) {
        this.getHandle().age = age;
    }
    
    @Override
    public void setAgeLock(final boolean lock) {
        this.getHandle().ageLocked = lock;
    }
    
    @Override
    public boolean getAgeLock() {
        return this.getHandle().ageLocked;
    }
}
