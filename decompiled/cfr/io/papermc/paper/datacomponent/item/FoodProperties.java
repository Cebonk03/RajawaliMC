/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.BuildableDataComponent;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface FoodProperties
extends BuildableDataComponent<FoodProperties, Builder> {
    @Contract(value="-> new", pure=true)
    public static Builder food() {
        return ItemComponentTypesBridge.bridge().food();
    }

    @Contract(pure=true)
    public @NonNegative int nutrition();

    @Contract(pure=true)
    public float saturation();

    @Contract(pure=true)
    public boolean canAlwaysEat();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<FoodProperties> {
        @Contract(value="_ -> this", mutates="this")
        public Builder canAlwaysEat(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder saturation(float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder nutrition(@NonNegative int var1);
    }
}

