// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public interface EntityFactory
{
    @NotNull
    EntitySnapshot createEntitySnapshot(@NotNull final String p0) throws IllegalArgumentException;
}
