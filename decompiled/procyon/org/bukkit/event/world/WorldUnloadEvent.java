// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class WorldUnloadEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public WorldUnloadEvent(@NotNull final World world) {
        super(world);
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return WorldUnloadEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return WorldUnloadEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
