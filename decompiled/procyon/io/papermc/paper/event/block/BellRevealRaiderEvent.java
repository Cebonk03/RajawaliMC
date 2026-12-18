// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.Raider;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockEvent;

@Deprecated(since = "1.19.4")
public class BellRevealRaiderEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Raider raider;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BellRevealRaiderEvent(@NotNull final Block bell, @NotNull final Raider raider) {
        super(bell);
        this.raider = raider;
    }
    
    @NotNull
    public Raider getEntity() {
        return this.raider;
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
        return BellRevealRaiderEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BellRevealRaiderEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
