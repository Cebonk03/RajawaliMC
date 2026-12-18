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
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Skeleton;

public class CraftSkeleton extends CraftAbstractSkeleton implements Skeleton
{
    public CraftSkeleton(final CraftServer server, final net.minecraft.world.entity.monster.skeleton.Skeleton entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.skeleton.Skeleton getHandle() {
        return (net.minecraft.world.entity.monster.skeleton.Skeleton)super.entity;
    }
    
    @Override
    public boolean isConverting() {
        return this.getHandle().isFreezeConverting();
    }
    
    @Override
    public int getConversionTime() {
        Preconditions.checkState(this.isConverting(), (Object)"Entity is not converting");
        return this.getHandle().conversionTime;
    }
    
    @Override
    public void setConversionTime(final int time) {
        if (time < 0) {
            this.getHandle().conversionTime = -1;
            this.getHandle().getEntityData().set(net.minecraft.world.entity.monster.skeleton.Skeleton.DATA_STRAY_CONVERSION_ID, false);
        }
        else {
            this.getHandle().startFreezeConversion(time);
        }
    }
    
    @Override
    public SkeletonType getSkeletonType() {
        return SkeletonType.NORMAL;
    }
    
    @Override
    public int inPowderedSnowTime() {
        return this.getHandle().inPowderSnowTime;
    }
}
