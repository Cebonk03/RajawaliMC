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
public interface AttackRange
{
    @Contract(value = "-> new", pure = true)
    default Builder attackRange() {
        return ItemComponentTypesBridge.bridge().attackRange();
    }
    
    @Contract(pure = true)
    float minReach();
    
    @Contract(pure = true)
    float maxReach();
    
    @Contract(pure = true)
    float minCreativeReach();
    
    @Contract(pure = true)
    float maxCreativeReach();
    
    @Contract(pure = true)
    float hitboxMargin();
    
    @Contract(pure = true)
    float mobFactor();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<AttackRange>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder minReach(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder maxReach(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder minCreativeReach(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder maxCreativeReach(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder hitboxMargin(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder mobFactor(final float p0);
    }
}
