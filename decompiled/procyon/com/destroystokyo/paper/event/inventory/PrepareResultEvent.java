// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.InventoryView;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.inventory.PrepareInventoryResultEvent;

@NullMarked
public class PrepareResultEvent extends PrepareInventoryResultEvent
{
    @ApiStatus.Internal
    public PrepareResultEvent(final InventoryView inventory, final ItemStack result) {
        super(inventory, result);
    }
    
    @Override
    public ItemStack getResult() {
        return super.getResult();
    }
    
    @Override
    public void setResult(final ItemStack result) {
        super.setResult(result);
    }
}
