/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.skeleton.Parched;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractSkeleton;
import org.bukkit.entity.Skeleton;

public class CraftParched
extends CraftAbstractSkeleton
implements org.bukkit.entity.Parched {
    private static transient /* synthetic */ String AXKdoYLBNv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftParched(CraftServer server, Parched entity) {
        super(server, entity);
    }

    @Override
    public Parched getHandle() {
        return (Parched)this.entity;
    }

    @Override
    public Skeleton.SkeletonType getSkeletonType() {
        return Skeleton.SkeletonType.PARCHED;
    }
}

