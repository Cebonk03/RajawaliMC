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
public interface BundleContents {
    @Contract(value="_ -> new", pure=true)
    public static BundleContents bundleContents(List<ItemStack> contents) {
        return (BundleContents)ItemComponentTypesBridge.bridge().bundleContents().addAll(contents).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder bundleContents() {
        return ItemComponentTypesBridge.bridge().bundleContents();
    }

    @Contract(pure=true)
    public @Unmodifiable List<ItemStack> contents();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<BundleContents> {
        @Contract(value="_ -> this", mutates="this")
        public Builder add(ItemStack var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addAll(List<ItemStack> var1);
    }
}

