// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DeathProtection
{
    @Contract(value = "_ -> new", pure = true)
    default DeathProtection deathProtection(final List<ConsumeEffect> deathEffects) {
        return deathProtection().addEffects(deathEffects).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder deathProtection() {
        return ItemComponentTypesBridge.bridge().deathProtection();
    }
    
    @Contract(value = "-> new", pure = true)
    List<ConsumeEffect> deathEffects();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<DeathProtection>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder addEffect(final ConsumeEffect p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addEffects(final List<ConsumeEffect> p0);
    }
}
