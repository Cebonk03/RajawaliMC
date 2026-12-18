// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.bukkit.block.Block;

public class EntityCombustByBlockEvent extends EntityCombustEvent
{
    private final Block combuster;
    
    @Deprecated(since = "1.21", forRemoval = true)
    @ApiStatus.Internal
    public EntityCombustByBlockEvent(@Nullable final Block combuster, @NotNull final Entity combustee, final int duration) {
        this(combuster, combustee, (float)duration);
    }
    
    @ApiStatus.Internal
    public EntityCombustByBlockEvent(@Nullable final Block combuster, @NotNull final Entity combustee, final float duration) {
        super(combustee, duration);
        this.combuster = combuster;
    }
    
    @Nullable
    public Block getCombuster() {
        return this.combuster;
    }
}
