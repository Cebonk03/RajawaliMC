// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Item;

public class ItemSpawnEvent extends EntitySpawnEvent
{
    @Deprecated(since = "1.13.2", forRemoval = true)
    @ApiStatus.Internal
    public ItemSpawnEvent(@NotNull final Item spawnee, final Location loc) {
        this(spawnee);
    }
    
    @ApiStatus.Internal
    public ItemSpawnEvent(@NotNull final Item spawnee) {
        super(spawnee);
    }
    
    @NotNull
    @Override
    public Item getEntity() {
        return (Item)this.entity;
    }
}
