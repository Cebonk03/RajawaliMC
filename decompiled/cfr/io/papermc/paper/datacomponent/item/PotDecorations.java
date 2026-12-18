/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.bukkit.inventory.ItemType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PotDecorations {
    @Contract(value="_, _, _, _ -> new", pure=true)
    public static PotDecorations potDecorations(@Nullable ItemType back, @Nullable ItemType left, @Nullable ItemType right, @Nullable ItemType front) {
        return (PotDecorations)PotDecorations.potDecorations().back(back).left(left).right(right).front(front).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder potDecorations() {
        return ItemComponentTypesBridge.bridge().potDecorations();
    }

    @Contract(pure=true)
    public @Nullable ItemType back();

    @Contract(pure=true)
    public @Nullable ItemType left();

    @Contract(pure=true)
    public @Nullable ItemType right();

    @Contract(pure=true)
    public @Nullable ItemType front();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<PotDecorations> {
        @Contract(value="_ -> this", mutates="this")
        public Builder back(@Nullable ItemType var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder left(@Nullable ItemType var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder right(@Nullable ItemType var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder front(@Nullable ItemType var1);
    }
}

