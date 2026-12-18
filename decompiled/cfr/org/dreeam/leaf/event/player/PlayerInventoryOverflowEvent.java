/*
 * Decompiled with CFR 0.152.
 */
package org.dreeam.leaf.event.player;

import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerInventoryOverflowEvent
extends PlayerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Inventory inventory;
    private final Map<Integer, ItemStack> overflowItemStacks;
    private static transient /* synthetic */ String RcMykRablb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PlayerInventoryOverflowEvent(Player player, Map<Integer, ItemStack> overflowItemStacks) {
        super(player);
        this.inventory = player.getInventory();
        this.overflowItemStacks = overflowItemStacks;
    }

    public Inventory getPlayerInventory() {
        return this.inventory;
    }

    public Map<Integer, ItemStack> getOverflowItemStacks() {
        return this.overflowItemStacks;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

