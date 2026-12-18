/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftSizedFireball;

public class CraftLargeFireball
extends CraftSizedFireball
implements org.bukkit.entity.LargeFireball {
    private static transient /* synthetic */ String aZFCluqPMy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftLargeFireball(CraftServer server, LargeFireball entity) {
        super(server, entity);
    }

    @Override
    public LargeFireball getHandle() {
        return (LargeFireball)this.entity;
    }

    @Override
    public void setYield(float yield) {
        super.setYield(yield);
        this.getHandle().explosionPower = (int)yield;
    }
}

