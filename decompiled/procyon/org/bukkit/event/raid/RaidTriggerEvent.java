// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.raid;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Raid;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class RaidTriggerEvent extends RaidEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public RaidTriggerEvent(@NotNull final Raid raid, @NotNull final World world, @NotNull final Player player) {
        super(raid, world);
        this.player = player;
    }
    
    @NotNull
    public Player getPlayer() {
        return this.player;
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
        return RaidTriggerEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return RaidTriggerEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
