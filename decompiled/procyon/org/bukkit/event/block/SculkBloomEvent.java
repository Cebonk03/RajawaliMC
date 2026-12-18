// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class SculkBloomEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private int charge;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public SculkBloomEvent(@NotNull final Block block, final int charge) {
        super(block);
        this.charge = charge;
    }
    
    public int getCharge() {
        return this.charge;
    }
    
    public void setCharge(final int charge) {
        Preconditions.checkArgument(charge >= 0 && charge <= 1000, charge + " is not in range [0, 1000]");
        this.charge = charge;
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
        return SculkBloomEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return SculkBloomEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
