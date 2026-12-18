// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import io.papermc.paper.registry.data.dialog.DialogInstancesProvider;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public non-sealed interface TextDialogInput extends DialogInput
{
    @Contract(pure = true)
    int width();
    
    @Contract(pure = true)
    Component label();
    
    @Contract(pure = true)
    boolean labelVisible();
    
    @Contract(pure = true)
    String initial();
    
    @Contract(pure = true)
    int maxLength();
    
    @Contract(pure = true)
    MultilineOptions multiline();
    
    @ApiStatus.NonExtendable
    public interface MultilineOptions
    {
        default MultilineOptions create(final Integer maxLines, final Integer height) {
            return DialogInstancesProvider.instance().multilineOptions(maxLines, height);
        }
        
        @Contract(pure = true)
        Integer maxLines();
        
        @Contract(pure = true)
        Integer height();
    }
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder width(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder labelVisible(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder initial(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder maxLength(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder multiline(final MultilineOptions p0);
        
        @Contract(value = "-> new", pure = true)
        TextDialogInput build();
    }
}
