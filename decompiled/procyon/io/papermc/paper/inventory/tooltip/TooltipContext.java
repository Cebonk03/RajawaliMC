// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.inventory.tooltip;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface TooltipContext
{
    @Contract("_, _ -> new")
    default TooltipContext create(final boolean advanced, final boolean creative) {
        return new TooltipContextImpl(advanced, creative);
    }
    
    @Contract("-> new")
    default TooltipContext create() {
        return new TooltipContextImpl(false, false);
    }
    
    boolean isAdvanced();
    
    boolean isCreative();
    
    @Contract("-> new")
    TooltipContext asAdvanced();
    
    @Contract("-> new")
    TooltipContext asCreative();
}
