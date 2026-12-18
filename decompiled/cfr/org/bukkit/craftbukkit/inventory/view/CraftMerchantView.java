/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.view.MerchantView;
import org.jetbrains.annotations.NotNull;

public class CraftMerchantView
extends CraftInventoryView<MerchantMenu, MerchantInventory>
implements MerchantView {
    private final Merchant trader;
    private static transient /* synthetic */ String fqIpzfCPlE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftMerchantView(HumanEntity player, MerchantInventory viewing, MerchantMenu container, Merchant trader) {
        super(player, viewing, container);
        this.trader = trader;
    }

    @Override
    @NotNull
    public org.bukkit.inventory.Merchant getMerchant() {
        return this.trader.getCraftMerchant();
    }
}

