// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.entity.RangedEntity;

public interface AbstractSkeleton extends Monster, RangedEntity
{
    @Deprecated(since = "1.17", forRemoval = true)
    @NotNull
    Skeleton.SkeletonType getSkeletonType();
    
    @Deprecated(since = "1.17", forRemoval = true)
    @Contract("_ -> fail")
    void setSkeletonType(final Skeleton.SkeletonType p0);
    
    boolean shouldBurnInDay();
    
    void setShouldBurnInDay(final boolean p0);
}
