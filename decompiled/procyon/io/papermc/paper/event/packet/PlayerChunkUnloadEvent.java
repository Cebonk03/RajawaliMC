// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.packet;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Chunk;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.world.ChunkEvent;

@NullMarked
public class PlayerChunkUnloadEvent extends ChunkEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    
    @ApiStatus.Internal
    public PlayerChunkUnloadEvent(final Chunk chunk, final Player player) {
        super(chunk);
        this.player = player;
    }
    
    public Player getPlayer() {
        return this.player;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerChunkUnloadEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerChunkUnloadEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
