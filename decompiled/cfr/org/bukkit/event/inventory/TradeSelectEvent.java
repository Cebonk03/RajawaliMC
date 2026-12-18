/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.inventory;

import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.view.MerchantView;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class TradeSelectEvent
extends InventoryInteractEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final int index;
    private static transient /* synthetic */ String XeBAPFWsQl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public TradeSelectEvent(@NotNull MerchantView transaction, int newIndex) {
        super(transaction);
        this.index = newIndex;
    }

    @Override
    @NotNull
    public MerchantInventory getInventory() {
        return (MerchantInventory)super.getInventory();
    }

    @NotNull
    public Merchant getMerchant() {
        return this.getInventory().getMerchant();
    }

    @Override
    @NotNull
    public MerchantView getView() {
        return (MerchantView)super.getView();
    }

    public int getIndex() {
        return this.index;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

