/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftGolem;
import org.bukkit.entity.IronGolem;

public class CraftIronGolem
extends CraftGolem
implements IronGolem {
    private static transient /* synthetic */ String yRjseZdToE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftIronGolem(CraftServer server, net.minecraft.world.entity.animal.golem.IronGolem entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.golem.IronGolem getHandle() {
        return (net.minecraft.world.entity.animal.golem.IronGolem)this.entity;
    }

    @Override
    public boolean isPlayerCreated() {
        return this.getHandle().isPlayerCreated();
    }

    @Override
    public void setPlayerCreated(boolean playerCreated) {
        this.getHandle().setPlayerCreated(playerCreated);
    }
}

