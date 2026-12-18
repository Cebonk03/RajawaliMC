/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.hanging;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class HangingBreakByEntityEvent
extends HangingBreakEvent {
    private final Entity remover;
    private static transient /* synthetic */ String CxUppsnFlH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public HangingBreakByEntityEvent(@NotNull Hanging hanging, @NotNull Entity remover) {
        this(hanging, remover, HangingBreakEvent.RemoveCause.ENTITY);
    }

    @ApiStatus.Internal
    public HangingBreakByEntityEvent(@NotNull Hanging hanging, @NotNull Entity remover, @NotNull HangingBreakEvent.RemoveCause cause) {
        super(hanging, cause);
        this.remover = remover;
    }

    @NotNull
    public Entity getRemover() {
        return this.remover;
    }
}

