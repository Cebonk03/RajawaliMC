// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Chunk;

public abstract class ChunkEvent extends WorldEvent
{
    protected Chunk chunk;
    
    protected ChunkEvent(@NotNull final Chunk chunk) {
        super(chunk.getWorld());
        this.chunk = chunk;
    }
    
    @NotNull
    public Chunk getChunk() {
        return this.chunk;
    }
}
