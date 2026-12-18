// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Piglin;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PiglinBarterEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final List<ItemStack> outcome;
    private final ItemStack input;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PiglinBarterEvent(@NotNull final Piglin piglin, @NotNull final ItemStack input, @NotNull final List<ItemStack> outcome) {
        super(piglin);
        this.input = input;
        this.outcome = outcome;
    }
    
    @NotNull
    @Override
    public Piglin getEntity() {
        return (Piglin)this.entity;
    }
    
    @NotNull
    public ItemStack getInput() {
        return this.input.clone();
    }
    
    @NotNull
    public List<ItemStack> getOutcome() {
        return this.outcome;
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
        return PiglinBarterEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PiglinBarterEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
