/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftLlama;
import org.bukkit.entity.TraderLlama;

public class CraftTraderLlama
extends CraftLlama
implements TraderLlama {
    private static transient /* synthetic */ String nZxKADoBMb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftTraderLlama(CraftServer server, net.minecraft.world.entity.animal.equine.TraderLlama entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.equine.TraderLlama getHandle() {
        return (net.minecraft.world.entity.animal.equine.TraderLlama)this.entity;
    }
}

