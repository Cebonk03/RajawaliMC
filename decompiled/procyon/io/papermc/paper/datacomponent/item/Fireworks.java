// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.FireworkEffect;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Fireworks
{
    @Contract(value = "_, _ -> new", pure = true)
    default Fireworks fireworks(final List<FireworkEffect> effects, final int flightDuration) {
        return fireworks().addEffects(effects).flightDuration(flightDuration).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder fireworks() {
        return ItemComponentTypesBridge.bridge().fireworks();
    }
    
    @Contract(pure = true)
    List<FireworkEffect> effects();
    
    @Contract(pure = true)
    int flightDuration();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<Fireworks>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder flightDuration(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addEffect(final FireworkEffect p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addEffects(final List<FireworkEffect> p0);
    }
}
