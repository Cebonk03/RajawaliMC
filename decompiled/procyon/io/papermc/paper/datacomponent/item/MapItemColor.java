// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.Color;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface MapItemColor
{
    @Contract(value = "-> new", pure = true)
    default Builder mapItemColor() {
        return ItemComponentTypesBridge.bridge().mapItemColor();
    }
    
    Color color();
    
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<MapItemColor>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder color(final Color p0);
    }
}
