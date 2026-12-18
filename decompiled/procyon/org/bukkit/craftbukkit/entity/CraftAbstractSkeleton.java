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
import org.bukkit.entity.Skeleton;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.AbstractSkeleton;

public abstract class CraftAbstractSkeleton extends CraftMonster implements AbstractSkeleton, CraftRangedEntity<net.minecraft.world.entity.monster.skeleton.AbstractSkeleton>
{
    public CraftAbstractSkeleton(final CraftServer server, final net.minecraft.world.entity.monster.skeleton.AbstractSkeleton entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.skeleton.AbstractSkeleton getHandle() {
        return (net.minecraft.world.entity.monster.skeleton.AbstractSkeleton)super.entity;
    }
    
    @Override
    public void setSkeletonType(final Skeleton.SkeletonType type) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public boolean shouldBurnInDay() {
        return this.getHandle().shouldBurnInDay();
    }
    
    @Override
    public void setShouldBurnInDay(final boolean shouldBurnInDay) {
        this.getHandle().setShouldBurnInDay(shouldBurnInDay);
    }
}
