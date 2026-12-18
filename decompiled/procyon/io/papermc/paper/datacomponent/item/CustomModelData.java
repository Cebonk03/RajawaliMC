// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.Color;
import java.util.List;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface CustomModelData
{
    @Contract(value = "-> new", pure = true)
    default Builder customModelData() {
        return ItemComponentTypesBridge.bridge().customModelData();
    }
    
    @Contract(pure = true)
    List<Float> floats();
    
    @Contract(pure = true)
    List<Boolean> flags();
    
    @Contract(pure = true)
    List<String> strings();
    
    @Contract(pure = true)
    List<Color> colors();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<CustomModelData>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder addFloat(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addFloats(final List<Float> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addFlag(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addFlags(final List<Boolean> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addString(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addStrings(final List<String> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addColor(final Color p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addColors(final List<Color> p0);
    }
}
