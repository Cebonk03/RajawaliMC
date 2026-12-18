/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public interface EntitySnapshot {
    @NotNull
    public Entity createEntity(@NotNull World var1);

    @NotNull
    public Entity createEntity(@NotNull Location var1);

    @NotNull
    public EntityType getEntityType();

    @NotNull
    @ApiStatus.Experimental
    public String getAsString();
}

