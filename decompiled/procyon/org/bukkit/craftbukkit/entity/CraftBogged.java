// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.Mob;
import org.bukkit.entity.Skeleton;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import org.bukkit.craftbukkit.CraftServer;
import io.papermc.paper.entity.PaperShearable;
import org.bukkit.entity.Bogged;

public class CraftBogged extends CraftAbstractSkeleton implements Bogged, PaperShearable
{
    public CraftBogged(final CraftServer server, final net.minecraft.world.entity.monster.skeleton.Bogged entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.skeleton.Bogged getHandle() {
        return (net.minecraft.world.entity.monster.skeleton.Bogged)super.entity;
    }
    
    @Override
    public Skeleton.SkeletonType getSkeletonType() {
        return Skeleton.SkeletonType.BOGGED;
    }
    
    @Override
    public boolean isSheared() {
        return this.getHandle().isSheared();
    }
    
    @Override
    public void setSheared(final boolean flag) {
        this.getHandle().setSheared(flag);
    }
}
