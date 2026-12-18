/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view.builder;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.Experimental
public interface MerchantInventoryViewBuilder<V extends InventoryView>
extends InventoryViewBuilder<V> {
    @Override
    public MerchantInventoryViewBuilder<V> copy();

    @Override
    public MerchantInventoryViewBuilder<V> title(@Nullable Component var1);

    public MerchantInventoryViewBuilder<V> merchant(Merchant var1);

    public MerchantInventoryViewBuilder<V> checkReachable(boolean var1);
}

