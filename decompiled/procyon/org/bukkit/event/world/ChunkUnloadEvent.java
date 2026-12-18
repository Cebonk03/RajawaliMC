// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Chunk;
import org.bukkit.event.HandlerList;

public class ChunkUnloadEvent extends ChunkEvent
{
    private static final HandlerList HANDLER_LIST;
    private boolean saveChunk;
    
    @ApiStatus.Internal
    public ChunkUnloadEvent(@NotNull final Chunk chunk) {
        this(chunk, true);
    }
    
    @ApiStatus.Internal
    public ChunkUnloadEvent(@NotNull final Chunk chunk, final boolean save) {
        super(chunk);
        this.saveChunk = save;
    }
    
    public boolean isSaveChunk() {
        return this.saveChunk;
    }
    
    public void setSaveChunk(final boolean saveChunk) {
        this.saveChunk = saveChunk;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return ChunkUnloadEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ChunkUnloadEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
