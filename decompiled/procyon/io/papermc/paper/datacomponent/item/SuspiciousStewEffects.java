// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import java.util.List;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface SuspiciousStewEffects
{
    @Contract(value = "_ -> new", pure = true)
    default SuspiciousStewEffects suspiciousStewEffects(final Collection<SuspiciousEffectEntry> effects) {
        return suspiciousStewEffects().addAll(effects).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder suspiciousStewEffects() {
        return ItemComponentTypesBridge.bridge().suspiciousStewEffects();
    }
    
    @Contract(pure = true)
    List<SuspiciousEffectEntry> effects();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<SuspiciousStewEffects>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder add(final SuspiciousEffectEntry p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addAll(final Collection<SuspiciousEffectEntry> p0);
    }
}
