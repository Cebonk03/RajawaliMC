/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.entity.RangedEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Skeleton;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface AbstractSkeleton
extends Monster,
RangedEntity {
    @Deprecated(since="1.17", forRemoval=true)
    @NotNull
    public Skeleton.SkeletonType getSkeletonType();

    @Deprecated(since="1.17", forRemoval=true)
    @Contract(value="_ -> fail")
    public void setSkeletonType(Skeleton.SkeletonType var1);

    public boolean shouldBurnInDay();

    public void setShouldBurnInDay(boolean var1);
}

