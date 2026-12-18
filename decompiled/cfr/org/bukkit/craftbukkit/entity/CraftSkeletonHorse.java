/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractHorse;
import org.bukkit.entity.Horse;

public class CraftSkeletonHorse
extends CraftAbstractHorse
implements org.bukkit.entity.SkeletonHorse {
    private static transient /* synthetic */ String NNPmTBaGAu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSkeletonHorse(CraftServer server, SkeletonHorse entity) {
        super(server, entity);
    }

    @Override
    public SkeletonHorse getHandle() {
        return (SkeletonHorse)this.entity;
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
    public void setTrapped(boolean trapped) {
        this.getHandle().setTrap(trapped);
    }

    @Override
    public int getTrapTime() {
        return this.getHandle().trapTime;
    }

    @Override
    public void setTrapTime(int trapTime) {
        this.getHandle().trapTime = trapTime;
    }
}

