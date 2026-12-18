/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class ItemSpawnEvent
extends EntitySpawnEvent {
    private static transient /* synthetic */ String XOmwgzfxBc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.13.2", forRemoval=true)
    @ApiStatus.Internal
    public ItemSpawnEvent(@NotNull Item spawnee, Location loc) {
        this(spawnee);
    }

    @ApiStatus.Internal
    public ItemSpawnEvent(@NotNull Item spawnee) {
        super(spawnee);
    }

    @Override
    @NotNull
    public Item getEntity() {
        return (Item)this.entity;
    }
}

