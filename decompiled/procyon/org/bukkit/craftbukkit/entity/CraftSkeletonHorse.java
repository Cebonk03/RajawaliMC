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
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.entity.Horse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.SkeletonHorse;

public class CraftSkeletonHorse extends CraftAbstractHorse implements SkeletonHorse
{
    public CraftSkeletonHorse(final CraftServer server, final net.minecraft.world.entity.animal.equine.SkeletonHorse entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.equine.SkeletonHorse getHandle() {
        return (net.minecraft.world.entity.animal.equine.SkeletonHorse)super.entity;
    }
    
    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.SKELETON_HORSE;
    }
    
    @Override
    public boolean isTrapped() {
        return this.getHandle().isTrap();
    }
    
    @Override
    public void setTrapped(final boolean trapped) {
        this.getHandle().setTrap(trapped);
    }
    
    @Override
    public int getTrapTime() {
        return this.getHandle().trapTime;
    }
    
    @Override
    public void setTrapTime(final int trapTime) {
        this.getHandle().trapTime = trapTime;
    }
}
