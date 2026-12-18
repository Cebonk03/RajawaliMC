/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.bukkit.Color;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DyedItemColor {
    @Contract(value="_ -> new", pure=true)
    public static DyedItemColor dyedItemColor(Color color) {
        return (DyedItemColor)DyedItemColor.dyedItemColor().color(color).build();
    }

    @Contract(value="-> new", pure=true)
    public static Builder dyedItemColor() {
        return ItemComponentTypesBridge.bridge().dyedItemColor();
    }

    @Contract(value="-> new", pure=true)
    public Color color();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<DyedItemColor> {
        @Contract(value="_ -> this", mutates="this")
        public Builder color(Color var1);
    }
}

