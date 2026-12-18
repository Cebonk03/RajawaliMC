/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface TooltipDisplay {
    @Contract(value="-> new", pure=true)
    public static Builder tooltipDisplay() {
        return ItemComponentTypesBridge.bridge().tooltipDisplay();
    }

    public boolean hideTooltip();

    public Set<DataComponentType> hiddenComponents();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<TooltipDisplay> {
        @Contract(value="_ -> this", mutates="this")
        public Builder hideTooltip(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addHiddenComponents(DataComponentType ... var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder hiddenComponents(Set<DataComponentType> var1);
    }
}

