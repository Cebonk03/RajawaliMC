/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.player;

import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.CartographyInventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CartographyItemEvent
extends InventoryClickEvent {
    private static transient /* synthetic */ String JQyeBmDwJD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public CartographyItemEvent(InventoryView view, InventoryType.SlotType type, int slot, ClickType click, InventoryAction action) {
        super(view, type, slot, click, action);
    }

    @ApiStatus.Internal
    public CartographyItemEvent(InventoryView view, InventoryType.SlotType type, int slot, ClickType click, InventoryAction action, int key) {
        super(view, type, slot, click, action, key);
    }

    @Override
    public CartographyInventory getInventory() {
        return (CartographyInventory)super.getInventory();
    }
}

