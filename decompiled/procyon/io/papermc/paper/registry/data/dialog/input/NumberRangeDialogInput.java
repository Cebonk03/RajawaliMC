// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public non-sealed interface NumberRangeDialogInput extends DialogInput
{
    @Contract(pure = true)
    int width();
    
    @Contract(pure = true)
    Component label();
    
    @Contract(pure = true)
    String labelFormat();
    
    @Contract(pure = true)
    float start();
    
    @Contract(pure = true)
    float end();
    
    @Contract(pure = true)
    Float initial();
    
    @Contract(pure = true)
    Float step();
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder width(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder labelFormat(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder initial(final Float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder step(final Float p0);
        
        @Contract(pure = true, value = "-> new")
        NumberRangeDialogInput build();
    }
}
