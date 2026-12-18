// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;

public interface EntitySnapshot
{
    @NotNull
    Entity createEntity(@NotNull final World p0);
    
    @NotNull
    Entity createEntity(@NotNull final Location p0);
    
    @NotNull
    EntityType getEntityType();
    
    @NotNull
    @ApiStatus.Experimental
    String getAsString();
}
