/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.inventory;

import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperInventoryMoveItemEvent
extends InventoryMoveItemEvent {
    public boolean calledSetItem;
    public boolean calledGetItem;
    private static transient /* synthetic */ String BcfNBgVZgd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperInventoryMoveItemEvent(Inventory sourceInventory, ItemStack itemStack, Inventory destinationInventory, boolean didSourceInitiate) {
        super(sourceInventory, itemStack, destinationInventory, didSourceInitiate);
    }

    @Override
    public ItemStack getItem() {
        this.calledGetItem = true;
        return super.getItem();
    }

    @Override
    public void setItem(ItemStack itemStack) {
        super.setItem(itemStack);
        this.calledSetItem = true;
    }
}

