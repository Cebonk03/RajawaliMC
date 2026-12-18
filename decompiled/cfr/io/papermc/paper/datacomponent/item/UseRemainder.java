/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface UseRemainder {
    @Contract(value="_ -> new", pure=true)
    public static UseRemainder useRemainder(ItemStack itemStack) {
        return ItemComponentTypesBridge.bridge().useRemainder(itemStack);
    }

    @Contract(value="-> new", pure=true)
    public ItemStack transformInto();
}

