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
public interface UseCooldown {
    @Contract(value="_ -> new", pure=true)
    public static Builder useCooldown(float seconds) {
        return ItemComponentTypesBridge.bridge().useCooldown(seconds);
    }

    @Contract(pure=true)
    public float seconds();

    @Contract(pure=true)
    public @Nullable Key cooldownGroup();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<UseCooldown> {
        @Contract(value="_ -> this", mutates="this")
        public Builder cooldownGroup(@Nullable Key var1);
    }
}

