/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface UseEffects {
    public static Builder useEffects() {
        return ItemComponentTypesBridge.bridge().useEffects();
    }

    @Contract(pure=true)
    public boolean canSprint();

    @Contract(pure=true)
    public boolean interactVibrations();

    @Contract(pure=true)
    public float speedMultiplier();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<UseEffects> {
        @Contract(value="_ -> this", mutates="this")
        public Builder canSprint(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder interactVibrations(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder speedMultiplier(float var1);
    }
}

