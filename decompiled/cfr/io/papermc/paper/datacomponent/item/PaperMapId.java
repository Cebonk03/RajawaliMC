/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.MapId;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperMapId(net.minecraft.world.level.saveddata.maps.MapId impl) implements MapId,
Handleable<net.minecraft.world.level.saveddata.maps.MapId>
{
    private static transient /* synthetic */ String cbcdNcFifa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.level.saveddata.maps.MapId getHandle() {
        return this.impl;
    }

    @Override
    public int id() {
        return this.impl.id();
    }
}

