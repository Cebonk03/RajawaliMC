// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.Color;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DyedItemColor
{
    @Contract(value = "_ -> new", pure = true)
    default DyedItemColor dyedItemColor(final Color color) {
        return dyedItemColor().color(color).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder dyedItemColor() {
        return ItemComponentTypesBridge.bridge().dyedItemColor();
    }
    
    @Contract(value = "-> new", pure = true)
    Color color();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<DyedItemColor>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder color(final Color p0);
    }
}
