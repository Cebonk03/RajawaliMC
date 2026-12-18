// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface UseEffects
{
    default Builder useEffects() {
        return ItemComponentTypesBridge.bridge().useEffects();
    }
    
    @Contract(pure = true)
    boolean canSprint();
    
    @Contract(pure = true)
    boolean interactVibrations();
    
    @Contract(pure = true)
    float speedMultiplier();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<UseEffects>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder canSprint(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder interactVibrations(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder speedMultiplier(final float p0);
    }
}
