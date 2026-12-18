/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractSkeleton;
import org.bukkit.entity.Skeleton;

public class CraftWitherSkeleton
extends CraftAbstractSkeleton
implements org.bukkit.entity.WitherSkeleton {
    private static transient /* synthetic */ String GvWfdLtMde = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftWitherSkeleton(CraftServer server, WitherSkeleton entity) {
        super(server, entity);
    }

    @Override
    public Skeleton.SkeletonType getSkeletonType() {
        return Skeleton.SkeletonType.WITHER;
    }
}

