/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view.builder;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.bukkit.craftbukkit.inventory.view.builder.CraftAbstractInventoryViewBuilder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;

public class CraftStandardInventoryViewBuilder<V extends InventoryView>
extends CraftAbstractInventoryViewBuilder<V> {
    private static transient /* synthetic */ String pbBKwwQJyf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftStandardInventoryViewBuilder(MenuType<?> handle) {
        super(handle);
        this.defaultTitle = ChestBlockEntity.DEFAULT_NAME;
    }

    @Override
    protected AbstractContainerMenu buildContainer(ServerPlayer player) {
        return this.handle.create(player.nextContainerCounter(), player.getInventory());
    }

    @Override
    public InventoryViewBuilder<V> copy() {
        CraftStandardInventoryViewBuilder<V> copy = new CraftStandardInventoryViewBuilder<V>(this.handle);
        copy.title = this.title;
        return copy;
    }
}

