// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import java.util.List;
import net.kyori.adventure.key.Key;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.datacomponent.BuildableDataComponent;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Consumable extends BuildableDataComponent<Consumable, Builder>
{
    @Contract(value = "-> new", pure = true)
    default Builder consumable() {
        return ItemComponentTypesBridge.bridge().consumable();
    }
    
    @Contract(pure = true)
    float consumeSeconds();
    
    @Contract(pure = true)
    ItemUseAnimation animation();
    
    @Contract(pure = true)
    Key sound();
    
    @Contract(pure = true)
    boolean hasConsumeParticles();
    
    @Contract(pure = true)
    List<ConsumeEffect> consumeEffects();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<Consumable>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder consumeSeconds(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder animation(final ItemUseAnimation p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder sound(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder hasConsumeParticles(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder effects(final List<ConsumeEffect> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addEffect(final ConsumeEffect p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addEffects(final List<ConsumeEffect> p0);
    }
}
