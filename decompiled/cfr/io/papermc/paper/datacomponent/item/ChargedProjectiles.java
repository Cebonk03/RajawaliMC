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
public interface ChargedProjectiles {
    @Contract(value="_ -> new", pure=true)
    public static ChargedProjectiles chargedProjectiles(List<ItemStack> projectiles) {
        return (ChargedProjectiles)ChargedProjectiles.chargedProjectiles().addAll(projectiles).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder chargedProjectiles() {
        return ItemComponentTypesBridge.bridge().chargedProjectiles();
    }

    @Contract(value="-> new", pure=true)
    public @Unmodifiable List<ItemStack> projectiles();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<ChargedProjectiles> {
        @Contract(value="_ -> this", mutates="this")
        public Builder add(ItemStack var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addAll(List<ItemStack> var1);
    }
}

