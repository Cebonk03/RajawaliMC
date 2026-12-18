/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.inventory;

import com.destroystokyo.paper.event.inventory.PrepareResultEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PrepareAnvilEvent
extends PrepareResultEvent {
    private static transient /* synthetic */ String fUQOwjmCwV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PrepareAnvilEvent(@NotNull AnvilView inventory, @Nullable ItemStack result) {
        super(inventory, result);
    }

    @Override
    @NotNull
    public AnvilInventory getInventory() {
        return (AnvilInventory)super.getInventory();
    }

    @Override
    public void setResult(@Nullable ItemStack result) {
        super.setResult(result);
    }

    @Override
    @NotNull
    public AnvilView getView() {
        return (AnvilView)super.getView();
    }
}

