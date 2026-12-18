/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.inventory.ItemType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Repairable {
    @Contract(value="_ -> new", pure=true)
    public static Repairable repairable(RegistryKeySet<ItemType> types) {
        return ItemComponentTypesBridge.bridge().repairable(types);
    }

    @Contract(value="-> new", pure=true)
    public RegistryKeySet<ItemType> types();
}

