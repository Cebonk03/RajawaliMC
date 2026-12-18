// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.blocksattacks;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemDamageFunction
{
    @Contract(value = "-> new", pure = true)
    default Builder itemDamageFunction() {
        return BlocksAttacksBridge.bridge().blocksAttacksItemDamageFunction();
    }
    
    float threshold();
    
    float base();
    
    float factor();
    
    int damageToApply(final float p0);
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<ItemDamageFunction>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder threshold(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder base(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder factor(final float p0);
    }
}
