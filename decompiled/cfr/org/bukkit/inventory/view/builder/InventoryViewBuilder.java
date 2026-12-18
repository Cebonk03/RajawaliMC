/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view.builder;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.Experimental
public interface InventoryViewBuilder<V extends InventoryView> {
    public InventoryViewBuilder<V> copy();

    public InventoryViewBuilder<V> title(@Nullable Component var1);

    public V build(HumanEntity var1);
}

