/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class ProjectileLaunchEvent
extends EntitySpawnEvent
implements Cancellable {
    private boolean cancelled;
    private static transient /* synthetic */ String bpVXKEejia = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public ProjectileLaunchEvent(@NotNull Entity entity) {
        super(entity);
    }

    @Override
    @NotNull
    public Projectile getEntity() {
        return (Projectile)this.entity;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}

