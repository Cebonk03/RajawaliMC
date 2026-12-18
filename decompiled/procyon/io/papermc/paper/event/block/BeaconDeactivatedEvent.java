// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.bukkit.Material;
import org.bukkit.block.Beacon;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class BeaconDeactivatedEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public BeaconDeactivatedEvent(final Block beacon) {
        super(beacon);
    }
    
    public Beacon getBeacon() {
        return (this.block.getType() == Material.BEACON) ? ((Beacon)this.block.getState()) : null;
    }
    
    @Override
    public HandlerList getHandlers() {
        return BeaconDeactivatedEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BeaconDeactivatedEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
