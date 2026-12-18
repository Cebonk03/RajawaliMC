/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.inventory;

import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HopperInventorySearchEvent
extends BlockEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private Inventory inventory;
    private final ContainerType containerType;
    private final Block searchBlock;
    private static transient /* synthetic */ String kynTaTFMaM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public HopperInventorySearchEvent(@Nullable Inventory inventory, @NotNull ContainerType containerType, @NotNull Block hopper, @NotNull Block searchBlock) {
        super(hopper);
        this.inventory = inventory;
        this.containerType = containerType;
        this.searchBlock = searchBlock;
    }

    public void setInventory(@Nullable Inventory inventory) {
        this.inventory = inventory;
    }

    @Nullable
    public Inventory getInventory() {
        return this.inventory;
    }

    @NotNull
    public ContainerType getContainerType() {
        return this.containerType;
    }

    @NotNull
    public Block getSearchBlock() {
        return this.searchBlock;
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

    public static enum ContainerType {
        SOURCE,
        DESTINATION;

    }
}

