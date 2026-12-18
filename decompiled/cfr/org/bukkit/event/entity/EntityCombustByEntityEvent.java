/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityCombustEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class EntityCombustByEntityEvent
extends EntityCombustEvent {
    private final Entity combuster;
    private static transient /* synthetic */ String FvWQTfnLPp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.21", forRemoval=true)
    @ApiStatus.Internal
    public EntityCombustByEntityEvent(@NotNull Entity combuster, @NotNull Entity combustee, int duration) {
        this(combuster, combustee, (float)duration);
    }

    @ApiStatus.Internal
    public EntityCombustByEntityEvent(@NotNull Entity combuster, @NotNull Entity combustee, float duration) {
        super(combustee, duration);
        this.combuster = combuster;
    }

    @NotNull
    public Entity getCombuster() {
        return this.combuster;
    }
}

