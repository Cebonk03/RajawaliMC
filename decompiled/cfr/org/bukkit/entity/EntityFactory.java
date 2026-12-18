/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.EntitySnapshot;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Experimental
public interface EntityFactory {
    @NotNull
    public EntitySnapshot createEntitySnapshot(@NotNull String var1) throws IllegalArgumentException;
}

