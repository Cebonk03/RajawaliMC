// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;

public class EntityCombustByEntityEvent extends EntityCombustEvent
{
    private final Entity combuster;
    
    @Deprecated(since = "1.21", forRemoval = true)
    @ApiStatus.Internal
    public EntityCombustByEntityEvent(@NotNull final Entity combuster, @NotNull final Entity combustee, final int duration) {
        this(combuster, combustee, (float)duration);
    }
    
    @ApiStatus.Internal
    public EntityCombustByEntityEvent(@NotNull final Entity combuster, @NotNull final Entity combustee, final float duration) {
        super(combustee, duration);
        this.combuster = combuster;
    }
    
    @NotNull
    public Entity getCombuster() {
        return this.combuster;
    }
}
