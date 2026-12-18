// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Chunk;
import org.bukkit.entity.Entity;
import java.util.List;
import org.bukkit.event.HandlerList;

public class EntitiesUnloadEvent extends ChunkEvent
{
    private static final HandlerList HANDLER_LIST;
    private final List<Entity> entities;
    
    @ApiStatus.Internal
    public EntitiesUnloadEvent(@NotNull final Chunk chunk, @NotNull final List<Entity> entities) {
        super(chunk);
        this.entities = entities;
    }
    
    @NotNull
    public List<Entity> getEntities() {
        return this.entities;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntitiesUnloadEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntitiesUnloadEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
