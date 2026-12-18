/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view.builder;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.Experimental
public interface LocationInventoryViewBuilder<V extends InventoryView>
extends InventoryViewBuilder<V> {
    @Override
    public LocationInventoryViewBuilder<V> copy();

    @Override
    public LocationInventoryViewBuilder<V> title(@Nullable Component var1);

    public LocationInventoryViewBuilder<V> checkReachable(boolean var1);

    public LocationInventoryViewBuilder<V> location(Location var1);
}

