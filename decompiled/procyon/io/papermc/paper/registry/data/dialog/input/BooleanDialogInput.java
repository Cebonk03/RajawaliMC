// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public non-sealed interface BooleanDialogInput extends DialogInput
{
    @Contract(pure = true)
    Component label();
    
    @Contract(pure = true)
    boolean initial();
    
    @Contract(pure = true)
    String onTrue();
    
    @Contract(pure = true)
    String onFalse();
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder initial(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder onTrue(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder onFalse(final String p0);
        
        @Contract(value = "-> new", pure = true)
        BooleanDialogInput build();
    }
}
