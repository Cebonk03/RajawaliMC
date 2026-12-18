// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import org.bukkit.event.Event;
import org.bukkit.event.Cancellable;

public abstract class InventoryInteractEvent extends InventoryEvent implements Cancellable
{
    private Result result;
    
    @ApiStatus.Internal
    public InventoryInteractEvent(@NotNull final InventoryView transaction) {
        super(transaction);
        this.result = Result.DEFAULT;
    }
    
    @NotNull
    public HumanEntity getWhoClicked() {
        return this.getView().getPlayer();
    }
    
    public void setResult(@NotNull final Result newResult) {
        this.result = newResult;
    }
    
    @NotNull
    public Result getResult() {
        return this.result;
    }
    
    @Override
    public boolean isCancelled() {
        return this.getResult() == Result.DENY;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.setResult(cancel ? Result.DENY : Result.ALLOW);
    }
}
