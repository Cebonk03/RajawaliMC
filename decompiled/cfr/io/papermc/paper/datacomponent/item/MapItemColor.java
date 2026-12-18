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
public interface MapItemColor {
    @Contract(value="-> new", pure=true)
    public static Builder mapItemColor() {
        return ItemComponentTypesBridge.bridge().mapItemColor();
    }

    public Color color();

    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<MapItemColor> {
        @Contract(value="_ -> this", mutates="this")
        public Builder color(Color var1);
    }
}

