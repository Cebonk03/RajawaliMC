// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Chunk;
import org.bukkit.event.HandlerList;

public class ChunkPopulateEvent extends ChunkEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public ChunkPopulateEvent(@NotNull final Chunk chunk) {
        super(chunk);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return ChunkPopulateEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ChunkPopulateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
