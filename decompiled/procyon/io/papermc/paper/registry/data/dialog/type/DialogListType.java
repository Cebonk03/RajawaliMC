// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.type;

import io.papermc.paper.registry.data.dialog.ActionButton;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.set.RegistrySet;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public non-sealed interface DialogListType extends DialogType
{
    @Contract(pure = true)
    RegistrySet<Dialog> dialogs();
    
    @Contract(pure = true)
    ActionButton exitAction();
    
    @Contract(pure = true)
    int columns();
    
    @Contract(pure = true)
    int buttonWidth();
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder exitAction(final ActionButton p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder columns(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder buttonWidth(final int p0);
        
        @Contract(value = "-> new", pure = true)
        DialogListType build();
    }
}
