// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.bukkit.block.Beacon;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class BeaconActivatedEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public BeaconActivatedEvent(final Block beacon) {
        super(beacon);
    }
    
    public Beacon getBeacon() {
        return (Beacon)this.block.getState();
    }
    
    @Override
    public HandlerList getHandlers() {
        return BeaconActivatedEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BeaconActivatedEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
