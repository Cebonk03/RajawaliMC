// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.hanging;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Entity;

public class HangingBreakByEntityEvent extends HangingBreakEvent
{
    private final Entity remover;
    
    @ApiStatus.Internal
    public HangingBreakByEntityEvent(@NotNull final Hanging hanging, @NotNull final Entity remover) {
        this(hanging, remover, RemoveCause.ENTITY);
    }
    
    @ApiStatus.Internal
    public HangingBreakByEntityEvent(@NotNull final Hanging hanging, @NotNull final Entity remover, @NotNull final RemoveCause cause) {
        super(hanging, cause);
        this.remover = remover;
    }
    
    @NotNull
    public Entity getRemover() {
        return this.remover;
    }
}
