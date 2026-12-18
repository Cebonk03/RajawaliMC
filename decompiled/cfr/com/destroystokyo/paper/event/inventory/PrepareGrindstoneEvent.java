/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.inventory;

import com.destroystokyo.paper.event.inventory.PrepareResultEvent;
import org.bukkit.Warning;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(since="1.16.1")
@Warning
public class PrepareGrindstoneEvent
extends PrepareResultEvent {
    private static transient /* synthetic */ String HTCrzQAHbc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PrepareGrindstoneEvent(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        super(inventory, result);
    }

    @Override
    @NotNull
    public GrindstoneInventory getInventory() {
        return (GrindstoneInventory)super.getInventory();
    }
}

