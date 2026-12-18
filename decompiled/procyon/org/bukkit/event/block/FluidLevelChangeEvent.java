// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class FluidLevelChangeEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private BlockData newData;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public FluidLevelChangeEvent(@NotNull final Block fluid, @NotNull final BlockData newData) {
        super(fluid);
        this.newData = newData;
    }
    
    @NotNull
    public BlockData getNewData() {
        return this.newData;
    }
    
    public void setNewData(@NotNull final BlockData newData) {
        Preconditions.checkArgument(newData != null, (Object)"newData null");
        Preconditions.checkArgument(this.newData.getMaterial().equals(newData.getMaterial()), (Object)"Cannot change fluid type");
        this.newData = newData.clone();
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
        return FluidLevelChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return FluidLevelChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
