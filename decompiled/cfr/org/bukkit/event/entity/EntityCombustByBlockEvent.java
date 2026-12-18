/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityCombustEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EntityCombustByBlockEvent
extends EntityCombustEvent {
    private final Block combuster;
    private static transient /* synthetic */ String JehRDgXiYJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.21", forRemoval=true)
    @ApiStatus.Internal
    public EntityCombustByBlockEvent(@Nullable Block combuster, @NotNull Entity combustee, int duration) {
        this(combuster, combustee, (float)duration);
    }

    @ApiStatus.Internal
    public EntityCombustByBlockEvent(@Nullable Block combuster, @NotNull Entity combustee, float duration) {
        super(combustee, duration);
        this.combuster = combuster;
    }

    @Nullable
    public Block getCombuster() {
        return this.combuster;
    }
}

