/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemContainerContents {
    @Contract(value="_ -> new", pure=true)
    public static ItemContainerContents containerContents(List<ItemStack> contents) {
        return (ItemContainerContents)ItemContainerContents.containerContents().addAll(contents).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder containerContents() {
        return ItemComponentTypesBridge.bridge().itemContainerContents();
    }

    @Contract(value="-> new", pure=true)
    public @Unmodifiable List<ItemStack> contents();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<ItemContainerContents> {
        @Contract(value="_ -> this", mutates="this")
        public Builder add(ItemStack var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addAll(List<ItemStack> var1);
    }
}

