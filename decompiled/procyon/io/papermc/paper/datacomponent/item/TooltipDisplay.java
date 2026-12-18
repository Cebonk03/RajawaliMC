// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.DataComponentType;
import java.util.Set;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface TooltipDisplay
{
    @Contract(value = "-> new", pure = true)
    default Builder tooltipDisplay() {
        return ItemComponentTypesBridge.bridge().tooltipDisplay();
    }
    
    boolean hideTooltip();
    
    Set<DataComponentType> hiddenComponents();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<TooltipDisplay>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder hideTooltip(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addHiddenComponents(final DataComponentType... p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder hiddenComponents(final Set<DataComponentType> p0);
    }
}
