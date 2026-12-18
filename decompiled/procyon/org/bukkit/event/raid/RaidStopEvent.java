// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.raid;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Raid;
import org.bukkit.event.HandlerList;

public class RaidStopEvent extends RaidEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Reason reason;
    
    @ApiStatus.Internal
    public RaidStopEvent(@NotNull final Raid raid, @NotNull final World world, @NotNull final Reason reason) {
        super(raid, world);
        this.reason = reason;
    }
    
    @NotNull
    public Reason getReason() {
        return this.reason;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return RaidStopEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return RaidStopEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Reason
    {
        PEACE, 
        TIMEOUT, 
        FINISHED, 
        UNSPAWNABLE, 
        NOT_IN_VILLAGE;
    }
}
