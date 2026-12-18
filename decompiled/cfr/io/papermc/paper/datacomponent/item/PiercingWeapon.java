/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PiercingWeapon {
    public static Builder piercingWeapon() {
        return ItemComponentTypesBridge.bridge().piercingWeapon();
    }

    public boolean dealsKnockback();

    public boolean dismounts();

    public @Nullable Key sound();

    public @Nullable Key hitSound();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<PiercingWeapon> {
        @Contract(value="_ -> this", mutates="this")
        public Builder dealsKnockback(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder dismounts(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder sound(@Nullable Key var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder hitSound(@Nullable Key var1);
    }
}

