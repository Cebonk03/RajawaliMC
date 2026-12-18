// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.datacomponent.BuildableDataComponent;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface FoodProperties extends BuildableDataComponent<FoodProperties, Builder>
{
    @Contract(value = "-> new", pure = true)
    default Builder food() {
        return ItemComponentTypesBridge.bridge().food();
    }
    
    @Contract(pure = true)
    int nutrition();
    
    @Contract(pure = true)
    float saturation();
    
    @Contract(pure = true)
    boolean canAlwaysEat();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<FoodProperties>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder canAlwaysEat(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder saturation(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder nutrition(final int p0);
    }
}
