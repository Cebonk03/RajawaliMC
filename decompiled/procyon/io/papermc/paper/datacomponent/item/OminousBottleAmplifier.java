// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface OminousBottleAmplifier
{
    @Contract(value = "_ -> new", pure = true)
    default OminousBottleAmplifier amplifier(final int amplifier) {
        return ItemComponentTypesBridge.bridge().ominousBottleAmplifier(amplifier);
    }
    
    @Contract(pure = true)
    int amplifier();
}
