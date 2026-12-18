/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.inventory;

import org.bukkit.event.inventory.PrepareInventoryResultEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class PrepareResultEvent
extends PrepareInventoryResultEvent {
    private static transient /* synthetic */ String HqFMYZEbDp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PrepareResultEvent(InventoryView inventory, @Nullable ItemStack result) {
        super(inventory, result);
    }

    @Override
    public @Nullable ItemStack getResult() {
        return super.getResult();
    }

    @Override
    public void setResult(@Nullable ItemStack result) {
        super.setResult(result);
    }
}

