// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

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
import org.bukkit.entity.Parched;

public class CraftParched extends CraftAbstractSkeleton implements Parched
{
    public CraftParched(final CraftServer server, final net.minecraft.world.entity.monster.skeleton.Parched entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.skeleton.Parched getHandle() {
        return (net.minecraft.world.entity.monster.skeleton.Parched)super.entity;
    }
    
    @Override
    public Skeleton.SkeletonType getSkeletonType() {
        return Skeleton.SkeletonType.PARCHED;
    }
}
